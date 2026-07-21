"""
COMPLETE EXTRACTION SYSTEM - All-in-One
Jordanian ID Card (Dual-Sided) & Salary Statement Extraction & Validation

Everything needed for production:
- JordanianIDExtractor (front + back)
- SalaryStatementExtractor (PDF)
- DocumentValidator (name matching + date validation)
- DocumentStorage (JSON persistence)
- FastAPI endpoint

Version: 2.0
Status: Production Ready
Date: July 2026

Install: pip install fastapi uvicorn pillow pytesseract pdf2image fuzzywuzzy python-Levenshtein
Run: python complete_extraction_system.py
Test: http://localhost:8000/docs
"""

import pytesseract
from pdf2image import convert_from_path
from PIL import Image, ImageEnhance
from fuzzywuzzy import fuzz
from datetime import datetime
from pathlib import Path
from typing import Dict, Tuple, Optional
import json
import os
import re
import logging
import tempfile
import io

# FastAPI imports
from fastapi import FastAPI, UploadFile, File, Form
from pydantic import BaseModel
import uvicorn

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

# Configuration
OCR_CONFIDENCE_THRESHOLD = 0.75
FUZZY_MATCH_THRESHOLD = 0.90
JSON_STORAGE_PATH = "./extracted_documents"
CURRENT_MONTH = datetime.now().strftime("%Y-%m")

# Create storage directory
Path(JSON_STORAGE_PATH).mkdir(parents=True, exist_ok=True)


# ============================================================================
# PART 1: JORDANIAN ID EXTRACTOR (Dual-Sided)
# ============================================================================

class JordanianIDExtractor:
    """
    Extract information from dual-sided Jordanian Personal ID Card
    
    Front Side: Full Name, National ID Number
    Back Side: Expiration Date, Nationality, Issue Date
    """
    
    REQUIRED_FIELDS = ["fullName", "nationalId"]
    OPTIONAL_FIELDS = ["expiryDate", "nationality"]
    
    def __init__(self, confidence_threshold: float = 0.75):
        self.confidence_threshold = confidence_threshold
    
    def extract_both_sides(
        self,
        front_image: Image.Image,
        back_image: Image.Image
    ) -> Dict:
        """Extract information from both front and back of ID card"""
        
        logger.info("Starting dual-sided Jordanian ID card extraction")
        
        try:
            # Extract from front
            front_result = self.extract_front_side(front_image)
            
            # Extract from back
            back_result = self.extract_back_side(back_image)
            
            # Check if both extractions were successful
            if front_result["status"] != "Valid" or back_result["status"] != "Valid":
                logger.warning("One or both sides failed extraction")
                return {
                    "status": "Failed",
                    "failureReason": "ExtractionFailed",
                    "frontExtraction": front_result,
                    "backExtraction": back_result,
                    "message": "Could not extract data from one or both sides of ID card",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Merge data from both sides
            merged_data = self._merge_extracted_data(
                front_result["extractedData"],
                back_result["extractedData"]
            )
            
            # Validate merged data
            validation = self._validate_merged_data(merged_data)
            if validation["status"] == "Failed":
                return validation
            
            # Calculate overall confidence
            overall_confidence = (
                front_result["extractionConfidence"] +
                back_result["extractionConfidence"]
            ) / 2
            
            logger.info(f"Dual-sided extraction successful. Confidence: {overall_confidence}")
            
            return {
                "status": "Valid",
                "extractedData": merged_data,
                "frontExtraction": front_result,
                "backExtraction": back_result,
                "extractionConfidence": round(overall_confidence, 2),
                "ocrConfidence": round((
                    front_result["ocrConfidence"] +
                    back_result["ocrConfidence"]
                ) / 2, 2),
                "extractedAt": datetime.now().isoformat(),
                "validationNotes": "Successfully extracted data from both front and back"
            }
        
        except Exception as e:
            logger.error(f"Error in dual-sided extraction: {str(e)}")
            return {
                "status": "Error",
                "message": f"Failed to process ID card: {str(e)}",
                "extractedAt": datetime.now().isoformat()
            }
    
    def extract_front_side(self, image: Image.Image) -> Dict:
        """Extract information from front of ID card"""
        
        logger.info("Extracting front side of ID card")
        
        try:
            # Validate image
            validation = self._validate_image(image)
            if validation["status"] == "Failed":
                return validation
            
            # Extract text
            extracted_text, ocr_confidence = self._extract_text_from_image(image)
            
            logger.info(f"Front side OCR Confidence: {ocr_confidence}")
            
            # Check threshold
            if ocr_confidence < self.confidence_threshold:
                logger.warning(f"Front side OCR below threshold: {ocr_confidence}")
                return {
                    "status": "Failed",
                    "failureReason": "LowOCRConfidence",
                    "ocrConfidence": ocr_confidence,
                    "message": f"Front side image quality too low. OCR confidence: {ocr_confidence:.0%}",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Parse front side data
            parsed_data = self._parse_front_side_data(extracted_text)
            
            # Validate required fields from front
            if not parsed_data.get("fullName"):
                return {
                    "status": "Failed",
                    "failureReason": "MissingName",
                    "message": "Could not extract name from front side",
                    "extractedAt": datetime.now().isoformat()
                }
            
            if not parsed_data.get("nationalId"):
                return {
                    "status": "Failed",
                    "failureReason": "MissingNationalId",
                    "message": "Could not extract national ID from front side",
                    "extractedAt": datetime.now().isoformat()
                }
            
            extraction_confidence = self._calculate_confidence(parsed_data, ocr_confidence)
            
            return {
                "status": "Valid",
                "extractedData": {
                    "fullName": parsed_data.get("fullName", ""),
                    "nationalId": parsed_data.get("nationalId", ""),
                    "dateOfBirth": parsed_data.get("dateOfBirth", "")
                },
                "extractionConfidence": round(extraction_confidence, 2),
                "ocrConfidence": round(ocr_confidence, 2),
                "extractedAt": datetime.now().isoformat(),
                "side": "Front"
            }
        
        except Exception as e:
            logger.error(f"Error extracting front side: {str(e)}")
            return {
                "status": "Error",
                "message": f"Failed to process front side: {str(e)}",
                "extractedAt": datetime.now().isoformat()
            }
    
    def extract_back_side(self, image: Image.Image) -> Dict:
        """Extract information from back of ID card"""
        
        logger.info("Extracting back side of ID card")
        
        try:
            # Validate image
            validation = self._validate_image(image)
            if validation["status"] == "Failed":
                return validation
            
            # Extract text
            extracted_text, ocr_confidence = self._extract_text_from_image(image)
            
            logger.info(f"Back side OCR Confidence: {ocr_confidence}")
            
            # Check threshold
            if ocr_confidence < self.confidence_threshold:
                logger.warning(f"Back side OCR below threshold: {ocr_confidence}")
                return {
                    "status": "Failed",
                    "failureReason": "LowOCRConfidence",
                    "ocrConfidence": ocr_confidence,
                    "message": f"Back side image quality too low. OCR confidence: {ocr_confidence:.0%}",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Parse back side data
            parsed_data = self._parse_back_side_data(extracted_text)
            
            extraction_confidence = self._calculate_confidence(parsed_data, ocr_confidence)
            
            return {
                "status": "Valid",
                "extractedData": {
                    "expiryDate": parsed_data.get("expiryDate", ""),
                    "nationality": parsed_data.get("nationality", "Jordan"),
                    "issueDate": parsed_data.get("issueDate", "")
                },
                "extractionConfidence": round(extraction_confidence, 2),
                "ocrConfidence": round(ocr_confidence, 2),
                "extractedAt": datetime.now().isoformat(),
                "side": "Back"
            }
        
        except Exception as e:
            logger.error(f"Error extracting back side: {str(e)}")
            return {
                "status": "Error",
                "message": f"Failed to process back side: {str(e)}",
                "extractedAt": datetime.now().isoformat()
            }
    
    def _parse_front_side_data(self, extracted_text: str) -> Dict:
        """Parse data from front side"""
        parsed = {}
        text = extracted_text.replace('\n', ' ').strip()
        
        # Extract National ID (10 digits)
        id_match = re.search(r'\b(\d{10})\b', text)
        if id_match:
            parsed["nationalId"] = id_match.group(1)
        
        # Extract name
        name_match = re.search(
            r'(?:name|الاسم|اسم)\s*:?\s*([A-Za-z\u0600-\u06FF\s]+?)(?=\d|\n|$)',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if name_match:
            parsed["fullName"] = name_match.group(1).strip()
        
        # Extract date of birth
        dob_match = re.search(
            r'(?:born|birth|dob|الميلاد)\s*:?\s*(\d{1,2}[/-]\d{1,2}[/-]\d{2,4})',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if dob_match:
            parsed["dateOfBirth"] = dob_match.group(1)
        
        logger.info(f"Front side data: {list(parsed.keys())}")
        return parsed
    
    def _parse_back_side_data(self, extracted_text: str) -> Dict:
        """Parse data from back side"""
        parsed = {}
        text = extracted_text.replace('\n', ' ').strip()
        
        # Extract expiry date
        expiry_match = re.search(
            r'(?:expiry|expire|valid until|صلاحية|حتى)\s*:?\s*(\d{1,4}[/-]\d{1,2}[/-]\d{1,4})',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if expiry_match:
            expiry_str = expiry_match.group(1)
            parsed["expiryDate"] = self._normalize_date_format(expiry_str)
        
        # Extract issue date
        issue_match = re.search(
            r'(?:issue|issued|from|من)\s*:?\s*(\d{1,4}[/-]\d{1,2}[/-]\d{1,4})',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if issue_match:
            issue_str = issue_match.group(1)
            parsed["issueDate"] = self._normalize_date_format(issue_str)
        
        # Nationality
        nationality_match = re.search(
            r'(?:nationality|جنسية)\s*:?\s*([A-Za-z\u0600-\u06FF]+)',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if nationality_match:
            nationality = nationality_match.group(1).strip()
            parsed["nationality"] = "Jordan" if "jordan" in nationality.lower() or "ردن" in nationality else nationality
        else:
            parsed["nationality"] = "Jordan"
        
        logger.info(f"Back side data: {list(parsed.keys())}")
        return parsed
    
    def _normalize_date_format(self, date_str: str) -> str:
        """Normalize date format to YYYY-MM-DD"""
        formats = [
            "%d/%m/%Y", "%m/%d/%Y", "%Y-%m-%d",
            "%d-%m-%Y", "%Y/%m/%d",
        ]
        
        for date_format in formats:
            try:
                parsed_date = datetime.strptime(date_str.strip(), date_format)
                return parsed_date.strftime("%Y-%m-%d")
            except ValueError:
                continue
        
        logger.warning(f"Could not parse date format: {date_str}")
        return date_str
    
    def _merge_extracted_data(self, front_data: Dict, back_data: Dict) -> Dict:
        """Merge data from both front and back sides"""
        merged = {
            "fullName": front_data.get("fullName", ""),
            "nationalId": front_data.get("nationalId", ""),
            "dateOfBirth": front_data.get("dateOfBirth", ""),
            "expiryDate": back_data.get("expiryDate", ""),
            "issueDate": back_data.get("issueDate", ""),
            "nationality": back_data.get("nationality", "Jordan"),
            "documentType": "Jordanian Personal ID (Front & Back)"
        }
        
        logger.info(f"Merged data fields: {list(merged.keys())}")
        return merged
    
    def _validate_merged_data(self, merged_data: Dict) -> Dict:
        """Validate merged data"""
        missing_fields = []
        
        for field in self.REQUIRED_FIELDS:
            if field not in merged_data or not merged_data[field]:
                missing_fields.append(field)
        
        if missing_fields:
            logger.warning(f"Missing required fields: {missing_fields}")
            return {
                "status": "Failed",
                "failureReason": "MissingFields",
                "missingFields": missing_fields,
                "message": f"Could not extract required fields: {', '.join(missing_fields)}",
                "extractedAt": datetime.now().isoformat()
            }
        
        # Check if ID is expired
        if merged_data.get("expiryDate"):
            if self._is_id_expired(merged_data["expiryDate"]):
                logger.warning("ID card is expired")
                return {
                    "status": "Failed",
                    "failureReason": "ExpiredId",
                    "expiryDate": merged_data["expiryDate"],
                    "message": f"ID card expired on {merged_data['expiryDate']}",
                    "extractedAt": datetime.now().isoformat()
                }
        
        return {"status": "Valid"}
    
    def _is_id_expired(self, expiry_date_str: str) -> bool:
        """Check if ID card has expired"""
        try:
            expiry_date = datetime.strptime(expiry_date_str, "%Y-%m-%d")
            return expiry_date < datetime.now()
        except ValueError:
            logger.warning(f"Could not parse expiry date: {expiry_date_str}")
            return False
    
    def _validate_image(self, image: Image.Image) -> Dict:
        """Validate image before processing"""
        if image.size[0] < 200 or image.size[1] < 200:
            return {
                "status": "Failed",
                "failureReason": "ImageTooSmall",
                "message": "Image resolution too low. Minimum 200x200 pixels required.",
                "extractedAt": datetime.now().isoformat()
            }
        
        if image.mode not in ['RGB', 'RGBA', 'L']:
            try:
                image = image.convert('RGB')
            except:
                return {
                    "status": "Failed",
                    "failureReason": "InvalidImageFormat",
                    "message": "Unable to process image format",
                    "extractedAt": datetime.now().isoformat()
                }
        
        return {"status": "Valid"}
    
    def _extract_text_from_image(self, image: Image.Image) -> Tuple[str, float]:
        """Extract text using OCR"""
        try:
            image = self._enhance_image(image)
            extracted_text = pytesseract.image_to_string(image, lang='ara+eng')
            confidence = self._estimate_confidence(extracted_text, len(extracted_text) > 100)
            return extracted_text, confidence
        except pytesseract.TesseractNotFoundError:
            logger.error("Tesseract not installed")
            raise
        except Exception as e:
            logger.error(f"OCR extraction failed: {str(e)}")
            raise
    
    def _enhance_image(self, image: Image.Image) -> Image.Image:
        """Enhance image for better OCR"""
        enhancer = ImageEnhance.Contrast(image)
        image = enhancer.enhance(1.5)
        
        enhancer = ImageEnhance.Sharpness(image)
        image = enhancer.enhance(2.0)
        
        return image
    
    def _estimate_confidence(self, text: str, has_good_length: bool) -> float:
        """Estimate OCR confidence"""
        if len(text) < 50:
            return 0.55
        elif len(text) < 100:
            return 0.70
        elif len(text) < 200:
            return 0.85
        else:
            return 0.95
    
    def _calculate_confidence(self, parsed_data: Dict, ocr_confidence: float) -> float:
        """Calculate overall confidence"""
        confidence = ocr_confidence
        
        fields_extracted = len([f for f in self.REQUIRED_FIELDS + self.OPTIONAL_FIELDS if parsed_data.get(f)])
        field_boost = (fields_extracted / len(self.REQUIRED_FIELDS + self.OPTIONAL_FIELDS)) * 0.1
        confidence = min(confidence + field_boost, 1.0)
        
        return confidence


# ============================================================================
# PART 2: SALARY STATEMENT EXTRACTOR
# ============================================================================

class SalaryStatementExtractor:
    """Extract information from Salary Statement PDF"""
    
    REQUIRED_FIELDS = ["employeeName", "salaryMonth"]
    OPTIONAL_FIELDS = ["netSalary", "companyName"]
    
    def __init__(self, confidence_threshold: float = 0.75):
        self.confidence_threshold = confidence_threshold
    
    def extract(self, pdf_path: str) -> Dict:
        """Extract salary statement information from PDF"""
        
        logger.info(f"Starting salary statement extraction from {pdf_path}")
        
        try:
            # Validate PDF file
            if not os.path.exists(pdf_path):
                return {
                    "status": "Failed",
                    "failureReason": "FileNotFound",
                    "message": f"PDF file not found: {pdf_path}",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Convert PDF to images
            images, conversion_success = self._convert_pdf_to_images(pdf_path)
            
            if not conversion_success or not images:
                return {
                    "status": "Failed",
                    "failureReason": "PDFConversionFailed",
                    "message": "Unable to process PDF file. File may be corrupted.",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Extract text
            extracted_text, ocr_confidence = self._extract_text_from_pdf(images[0])
            
            logger.info(f"OCR Confidence: {ocr_confidence}")
            
            # Check threshold
            if ocr_confidence < self.confidence_threshold:
                logger.warning(f"OCR confidence {ocr_confidence} below threshold")
                return {
                    "status": "Failed",
                    "failureReason": "LowOCRConfidence",
                    "ocrConfidence": ocr_confidence,
                    "message": f"PDF quality too low. OCR confidence: {ocr_confidence:.0%}. Please provide a clearer document.",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Parse salary data
            parsed_data = self._parse_salary_data(extracted_text)
            
            # Validate
            validation_status = self._validate_extracted_data(parsed_data)
            
            if validation_status["status"] == "Failed":
                return validation_status
            
            # Calculate confidence
            extraction_confidence = self._calculate_confidence(parsed_data, ocr_confidence)
            
            logger.info(f"Salary statement extraction successful. Confidence: {extraction_confidence}")
            
            return {
                "status": "Valid",
                "extractedData": {
                    "employeeName": parsed_data.get("employeeName", ""),
                    "salaryMonth": parsed_data.get("salaryMonth", ""),
                    "netSalary": parsed_data.get("netSalary", None),
                    "companyName": parsed_data.get("companyName", ""),
                    "documentType": "Salary Statement"
                },
                "extractionConfidence": round(extraction_confidence, 2),
                "ocrConfidence": round(ocr_confidence, 2),
                "extractedAt": datetime.now().isoformat(),
                "validationNotes": "Successfully extracted all required fields"
            }
        
        except Exception as e:
            logger.error(f"Error extracting salary statement: {str(e)}")
            return {
                "status": "Error",
                "message": f"Failed to process salary statement: {str(e)}",
                "extractedAt": datetime.now().isoformat()
            }
    
    def _convert_pdf_to_images(self, pdf_path: str) -> Tuple[list, bool]:
        """Convert PDF pages to images"""
        try:
            images = convert_from_path(pdf_path, first_page=1, last_page=1, dpi=300)
            return images, True
        except Exception as e:
            logger.error(f"PDF conversion failed: {str(e)}")
            return [], False
    
    def _extract_text_from_pdf(self, image: Image.Image) -> Tuple[str, float]:
        """Extract text from PDF image using OCR"""
        try:
            image = self._enhance_image(image)
            extracted_text = pytesseract.image_to_string(image, lang='ara+eng')
            confidence = self._estimate_confidence(extracted_text)
            return extracted_text, confidence
        except Exception as e:
            logger.error(f"Text extraction failed: {str(e)}")
            raise
    
    def _enhance_image(self, image: Image.Image) -> Image.Image:
        """Enhance PDF image for OCR"""
        if image.mode != 'L':
            image = image.convert('L')
        
        enhancer = ImageEnhance.Contrast(image)
        image = enhancer.enhance(1.3)
        
        enhancer = ImageEnhance.Sharpness(image)
        image = enhancer.enhance(1.5)
        
        return image
    
    def _estimate_confidence(self, text: str) -> float:
        """Estimate OCR confidence"""
        if len(text) < 100:
            return 0.60
        elif len(text) < 300:
            return 0.75
        elif len(text) < 600:
            return 0.85
        else:
            return 0.92
    
    def _parse_salary_data(self, extracted_text: str) -> Dict:
        """Parse salary information from extracted text"""
        parsed = {}
        text = extracted_text.replace('\n', ' ').strip()
        
        # Extract employee name
        name_match = re.search(
            r'(?:name|employee|الاسم|الموظف)\s*:?\s*([A-Za-z\u0600-\u06FF\s]+?)(?=\d|salary|net|gross|\n|$)',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if name_match:
            parsed["employeeName"] = name_match.group(1).strip()
        
        # Extract salary month
        month_match = re.search(
            r'(?:salary month|period|للشهر|الشهر)\s*:?\s*([A-Za-z]*\s*)?(\d{4})[/-](\d{1,2})|(\d{1,2})[/-](\d{4})',
            text,
            re.IGNORECASE
        )
        if month_match:
            if month_match.group(2):
                parsed["salaryMonth"] = f"{month_match.group(2)}-{month_match.group(3).zfill(2)}"
            elif month_match.group(4):
                parsed["salaryMonth"] = f"{month_match.group(5)}-{month_match.group(4).zfill(2)}"
        
        # Try month names
        if "salaryMonth" not in parsed:
            month_names = {
                'january': '01', 'february': '02', 'march': '03', 'april': '04',
                'may': '05', 'june': '06', 'july': '07', 'august': '08',
                'september': '09', 'october': '10', 'november': '11', 'december': '12',
                'jan': '01', 'feb': '02', 'mar': '03', 'apr': '04', 'may': '05',
                'jun': '06', 'jul': '07', 'aug': '08', 'sep': '09', 'oct': '10',
                'nov': '11', 'dec': '12'
            }
            
            for month_name, month_num in month_names.items():
                if month_name in text.lower():
                    year_match = re.search(r'(\d{4})', text)
                    if year_match:
                        parsed["salaryMonth"] = f"{year_match.group(1)}-{month_num}"
                        break
        
        # Extract net salary
        salary_match = re.search(
            r'(?:net\s+salary|basic salary|صافي|الراتب)\s*:?\s*[\$€£]?\s*([\d,]+\.?\d*)',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if salary_match:
            try:
                salary_str = salary_match.group(1).replace(',', '')
                parsed["netSalary"] = float(salary_str)
            except:
                pass
        
        # Extract company name
        company_match = re.search(
            r'(?:company|employer|organization|الشركة|الجهة)\s*:?\s*([A-Za-z\u0600-\u06FF\s&,.]+?)(?=\n|$)',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if company_match:
            parsed["companyName"] = company_match.group(1).strip()
        
        logger.info(f"Parsed salary data: {list(parsed.keys())}")
        
        return parsed
    
    def _validate_extracted_data(self, parsed_data: Dict) -> Dict:
        """Validate extracted salary data"""
        missing_fields = []
        
        for field in self.REQUIRED_FIELDS:
            if field not in parsed_data or not parsed_data[field]:
                missing_fields.append(field)
        
        if missing_fields:
            logger.warning(f"Missing required fields: {missing_fields}")
            return {
                "status": "Failed",
                "failureReason": "MissingFields",
                "missingFields": missing_fields,
                "message": f"Could not extract required fields: {', '.join(missing_fields)}. Please provide a clearer document.",
                "extractedAt": datetime.now().isoformat()
            }
        
        return {"status": "Valid"}
    
    def _calculate_confidence(self, parsed_data: Dict, ocr_confidence: float) -> float:
        """Calculate overall extraction confidence"""
        confidence = ocr_confidence
        
        fields_extracted = len([f for f in self.REQUIRED_FIELDS + self.OPTIONAL_FIELDS if parsed_data.get(f)])
        field_boost = (fields_extracted / len(self.REQUIRED_FIELDS + self.OPTIONAL_FIELDS)) * 0.1
        confidence = min(confidence + field_boost, 1.0)
        
        return confidence


# ============================================================================
# PART 3: VALIDATOR
# ============================================================================

class DocumentValidator:
    """Validate and compare extracted ID Card and Salary Statement data"""
    
    def __init__(self, fuzzy_threshold: float = 0.90):
        self.fuzzy_threshold = fuzzy_threshold
    
    def validate(
        self,
        id_card_data: Dict,
        salary_data: Dict,
        expected_month: str = None
    ) -> Dict:
        """Validate ID card and salary statement"""
        
        logger.info("Starting validation")
        
        # Validate inputs
        if id_card_data["status"] != "Valid" or salary_data["status"] != "Valid":
            return {
                "status": "Rejected",
                "reason": "ExtractionFailed",
                "message": "Could not extract required data from documents",
                "validatedAt": datetime.now().isoformat()
            }
        
        id_extracted = id_card_data.get("extractedData", {})
        salary_extracted = salary_data.get("extractedData", {})
        
        # Extract names and month
        id_name = id_extracted.get("fullName", "").strip()
        salary_name = salary_extracted.get("employeeName", "").strip()
        salary_month = salary_extracted.get("salaryMonth", "")
        
        # Name verification
        name_verification = self._verify_names(id_name, salary_name)
        
        # Date verification
        date_verification = self._verify_date(salary_month, expected_month)
        
        # Overall decision
        if name_verification["status"] == "Passed" and date_verification["status"] == "Passed":
            overall_status = "Approved"
        else:
            overall_status = "Rejected"
        
        logger.info(f"Validation result: {overall_status}")
        
        return {
            "status": overall_status,
            "nameVerification": name_verification,
            "dateVerification": date_verification,
            "extractedData": {
                "idCard": id_extracted,
                "salaryStatement": salary_extracted
            },
            "extractionConfidence": {
                "idCard": id_card_data.get("extractionConfidence", 0),
                "salaryStatement": salary_data.get("extractionConfidence", 0)
            },
            "validatedAt": datetime.now().isoformat()
        }
    
    def _verify_names(self, id_name: str, salary_name: str) -> Dict:
        """Verify that names match"""
        if not id_name or not salary_name:
            return {
                "status": "Failed",
                "reason": "MissingName",
                "message": "Could not extract name from one or both documents"
            }
        
        # Normalize names
        id_name_norm = id_name.lower().strip()
        salary_name_norm = salary_name.lower().strip()
        
        # Exact match
        if id_name_norm == salary_name_norm:
            return {
                "status": "Passed",
                "idName": id_name,
                "salaryName": salary_name,
                "matchType": "ExactMatch",
                "matchScore": 1.0,
                "message": "Names match exactly"
            }
        
        # Fuzzy match
        match_score = fuzz.token_set_ratio(id_name_norm, salary_name_norm) / 100.0
        
        if match_score >= self.fuzzy_threshold:
            return {
                "status": "Passed",
                "idName": id_name,
                "salaryName": salary_name,
                "matchType": "FuzzyMatch",
                "matchScore": round(match_score, 2),
                "message": f"Names match with {match_score*100:.0f}% similarity"
            }
        else:
            return {
                "status": "Failed",
                "reason": "NameMismatch",
                "idName": id_name,
                "salaryName": salary_name,
                "matchScore": round(match_score, 2),
                "message": f"Names don't match. Similarity: {match_score*100:.0f}%. Required: {self.fuzzy_threshold*100:.0f}%"
            }
    
    def _verify_date(self, salary_month: str, expected_month: str = None) -> Dict:
        """Verify salary month is current or acceptable"""
        if not salary_month:
            return {
                "status": "Failed",
                "reason": "MissingMonth",
                "message": "Could not extract salary month from document"
            }
        
        # Use current month if not specified
        if not expected_month:
            expected_month = CURRENT_MONTH
        
        # Normalize date format
        try:
            salary_date = datetime.strptime(salary_month, "%Y-%m")
            expected_date = datetime.strptime(expected_month, "%Y-%m")
        except ValueError:
            return {
                "status": "Failed",
                "reason": "InvalidDateFormat",
                "salaryMonth": salary_month,
                "message": "Invalid date format. Expected YYYY-MM"
            }
        
        # Calculate difference in months
        months_diff = (expected_date.year - salary_date.year) * 12 + \
                     (expected_date.month - salary_date.month)
        
        # Check if same calendar month
        if months_diff == 0:
            return {
                "status": "Passed",
                "salaryMonth": salary_month,
                "expectedMonth": expected_month,
                "isCurrentMonth": True,
                "monthsOld": 0,
                "message": "Salary statement is from current month"
            }
        
        elif months_diff < 0:
            return {
                "status": "Failed",
                "reason": "FutureDate",
                "salaryMonth": salary_month,
                "expectedMonth": expected_month,
                "message": "Salary statement is from a future date"
            }
        
        else:
            return {
                "status": "Failed",
                "reason": "OutdatedDocument",
                "salaryMonth": salary_month,
                "expectedMonth": expected_month,
                "monthsOld": months_diff,
                "message": f"Salary statement is {months_diff} month(s) old. Only current month accepted."
            }


# ============================================================================
# PART 4: FILE STORAGE
# ============================================================================

class DocumentStorage:
    """Store extracted and validated data as JSON files"""
    
    def __init__(self, storage_path: str = JSON_STORAGE_PATH):
        self.storage_path = storage_path
        Path(storage_path).mkdir(parents=True, exist_ok=True)
    
    def save_extraction(
        self,
        user_id: int,
        project_name: str,
        id_card_extraction: Dict,
        salary_extraction: Dict,
        validation_result: Dict
    ) -> Dict:
        """Save all extraction and validation data"""
        
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        filename = f"{user_id}_{project_name}_{timestamp}.json"
        filepath = os.path.join(self.storage_path, filename)
        
        output_data = {
            "metadata": {
                "userId": user_id,
                "projectName": project_name,
                "processedAt": datetime.now().isoformat(),
                "filename": filename
            },
            "idCardExtraction": id_card_extraction,
            "salaryStatementExtraction": salary_extraction,
            "validation": validation_result,
            "overallStatus": validation_result.get("status", "Unknown")
        }
        
        try:
            with open(filepath, 'w', encoding='utf-8') as f:
                json.dump(output_data, f, indent=2, ensure_ascii=False)
            
            logger.info(f"Saved extraction data to {filepath}")
            
            return {
                "status": "Saved",
                "filepath": filepath,
                "filename": filename
            }
        
        except Exception as e:
            logger.error(f"Failed to save data: {str(e)}")
            return {
                "status": "Error",
                "message": str(e)
            }


# ============================================================================
# PART 5: FASTAPI ENDPOINT
# ============================================================================

app = FastAPI(
    title="Complete Extraction System",
    description="Extract and validate Jordanian ID cards (dual-sided) and salary statements",
    version="2.0"
)


class DocumentMetadata(BaseModel):
    user_id: int
    project_name: str
    description: str = ""


@app.post("/extract-and-validate")
async def extract_and_validate_dual_sided(
    id_card_front: UploadFile = File(..., description="Jordanian ID Card - Front side (JPG, PNG)"),
    id_card_back: UploadFile = File(..., description="Jordanian ID Card - Back side (JPG, PNG)"),
    salary_statement: UploadFile = File(..., description="Salary Statement PDF"),
    metadata_json: str = Form(..., description="JSON metadata: {\"user_id\": int, \"project_name\": str}")
):
    """
    Extract and validate dual-sided Jordanian ID card + Salary Statement
    
    Example curl:
    curl -X POST http://localhost:8000/extract-and-validate \\
      -F "id_card_front=@id_front.jpg" \\
      -F "id_card_back=@id_back.jpg" \\
      -F "salary_statement=@salary.pdf" \\
      -F 'metadata_json={"user_id": 123, "project_name": "test"}'
    """
    
    logger.info("=" * 80)
    logger.info("NEW REQUEST - Dual-sided ID Card & Salary Statement Extraction")
    logger.info("=" * 80)
    
    try:
        # Parse metadata
        try:
            metadata_dict = json.loads(metadata_json)
            metadata = DocumentMetadata(**metadata_dict)
            logger.info(f"User ID: {metadata.user_id}, Project: {metadata.project_name}")
        except json.JSONDecodeError as e:
            logger.error(f"Invalid metadata JSON: {str(e)}")
            return {
                "status": "Error",
                "message": f"Invalid metadata JSON format: {str(e)}"
            }
        except ValueError as e:
            logger.error(f"Invalid metadata fields: {str(e)}")
            return {
                "status": "Error",
                "message": f"Invalid metadata fields: {str(e)}"
            }
        
        # =====================================================================
        # STEP 1: Read ID Card images
        # =====================================================================
        
        logger.info("Step 1: Reading ID Card images...")
        
        try:
            id_front_bytes = await id_card_front.read()
            id_front_image = Image.open(io.BytesIO(id_front_bytes))
            logger.info(f"Front image loaded: {id_front_image.size}")
            
            id_back_bytes = await id_card_back.read()
            id_back_image = Image.open(io.BytesIO(id_back_bytes))
            logger.info(f"Back image loaded: {id_back_image.size}")
        
        except Exception as e:
            logger.error(f"Failed to load ID card images: {str(e)}")
            return {
                "status": "Error",
                "message": f"Failed to process ID card images: {str(e)}"
            }
        
        # =====================================================================
        # STEP 2: Extract ID Card
        # =====================================================================
        
        logger.info("Step 2: Extracting ID Card data...")
        
        id_extractor = JordanianIDExtractor(confidence_threshold=0.75)
        id_extraction = id_extractor.extract_both_sides(id_front_image, id_back_image)
        
        logger.info(f"ID Card Extraction Status: {id_extraction['status']}")
        
        if id_extraction['status'] != "Valid":
            logger.error(f"ID Card extraction failed: {id_extraction.get('failureReason')}")
            
            storage = DocumentStorage()
            storage_result = storage.save_extraction(
                user_id=metadata.user_id,
                project_name=metadata.project_name,
                id_card_extraction=id_extraction,
                salary_extraction={"status": "Skipped", "reason": "ID extraction failed"},
                validation_result={"status": "Rejected", "reason": "ID extraction failed"}
            )
            
            return {
                "status": "Rejected",
                "extraction": {
                    "idCard": id_extraction,
                    "salaryStatement": None
                },
                "validation": {
                    "status": "Rejected",
                    "reason": "ID Card extraction failed"
                },
                "storage": storage_result
            }
        
        # =====================================================================
        # STEP 3: Extract Salary Statement
        # =====================================================================
        
        logger.info("Step 3: Reading Salary Statement PDF...")
        
        salary_bytes = await salary_statement.read()
        
        temp_pdf_path = None
        try:
            with tempfile.NamedTemporaryFile(delete=False, suffix=".pdf") as tmp_file:
                tmp_file.write(salary_bytes)
                temp_pdf_path = tmp_file.name
            
            logger.info(f"Salary Statement saved to temp file: {temp_pdf_path}")
            
            logger.info("Step 4: Extracting Salary Statement data...")
            
            salary_extractor = SalaryStatementExtractor(confidence_threshold=0.75)
            salary_extraction = salary_extractor.extract(temp_pdf_path)
            
            logger.info(f"Salary Statement Extraction Status: {salary_extraction['status']}")
        
        except Exception as e:
            logger.error(f"Failed to process salary statement: {str(e)}")
            
            storage = DocumentStorage()
            storage_result = storage.save_extraction(
                user_id=metadata.user_id,
                project_name=metadata.project_name,
                id_card_extraction=id_extraction,
                salary_extraction={"status": "Error", "message": str(e)},
                validation_result={"status": "Error", "reason": "Salary extraction failed"}
            )
            
            return {
                "status": "Error",
                "extraction": {
                    "idCard": id_extraction,
                    "salaryStatement": {"status": "Error", "message": str(e)}
                },
                "storage": storage_result
            }
        
        finally:
            if temp_pdf_path and os.path.exists(temp_pdf_path):
                os.unlink(temp_pdf_path)
                logger.info("Temporary PDF file deleted")
        
        # =====================================================================
        # STEP 4: Validate
        # =====================================================================
        
        logger.info("Step 5: Validating extracted data...")
        
        validator = DocumentValidator(fuzzy_threshold=0.90)
        validation_result = validator.validate(id_extraction, salary_extraction)
        
        logger.info(f"Validation Result: {validation_result['status']}")
        
        # =====================================================================
        # STEP 5: Store Results
        # =====================================================================
        
        logger.info("Step 6: Storing results...")
        
        storage = DocumentStorage()
        save_result = storage.save_extraction(
            user_id=metadata.user_id,
            project_name=metadata.project_name,
            id_card_extraction=id_extraction,
            salary_extraction=salary_extraction,
            validation_result=validation_result
        )
        
        logger.info(f"Results saved to: {save_result.get('filepath')}")
        
        # =====================================================================
        # Return Final Result
        # =====================================================================
        
        response = {
            "status": validation_result.get("status"),
            "extraction": {
                "idCard": {
                    "status": id_extraction.get("status"),
                    "extractedData": id_extraction.get("extractedData"),
                    "extractionConfidence": id_extraction.get("extractionConfidence"),
                    "frontExtraction": id_extraction.get("frontExtraction"),
                    "backExtraction": id_extraction.get("backExtraction"),
                    "failureReason": id_extraction.get("failureReason")
                },
                "salaryStatement": {
                    "status": salary_extraction.get("status"),
                    "extractedData": salary_extraction.get("extractedData"),
                    "extractionConfidence": salary_extraction.get("extractionConfidence"),
                    "failureReason": salary_extraction.get("failureReason")
                }
            },
            "validation": validation_result,
            "storage": save_result,
            "processedAt": datetime.now().isoformat()
        }
        
        logger.info("=" * 80)
        logger.info(f"FINAL STATUS: {response['status']}")
        logger.info("=" * 80)
        
        return response
    
    except Exception as e:
        logger.error(f"Unexpected error: {str(e)}", exc_info=True)
        return {
            "status": "Error",
            "message": f"Unexpected error: {str(e)}"
        }


@app.get("/health")
async def health_check():
    """Health check endpoint"""
    return {
        "status": "healthy",
        "timestamp": datetime.now().isoformat(),
        "version": "2.0"
    }


@app.get("/docs-example")
async def documentation():
    """Example usage documentation"""
    return {
        "title": "Complete Extraction System",
        "version": "2.0",
        "endpoint": "/extract-and-validate",
        "method": "POST",
        "example_curl": """
curl -X POST http://localhost:8000/extract-and-validate \\
  -F "id_card_front=@id_card_front.jpg" \\
  -F "id_card_back=@id_card_back.jpg" \\
  -F "salary_statement=@salary_statement.pdf" \\
  -F 'metadata_json={"user_id": 123, "project_name": "project_x"}'
        """
    }


if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)
