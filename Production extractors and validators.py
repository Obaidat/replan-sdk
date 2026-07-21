"""
Salary Statement & ID Card Extraction and Validation
Integrates with FastAPI UploadFile and PIL Image

Requirements:
- pip install pytesseract pdf2image pillow fuzzywuzzy python-Levenshtein
- Install Tesseract-OCR: https://github.com/UB-Mannheim/tesseract/wiki

Author: AI & Data Team
Date: July 2026
"""

import io

import pytesseract
from pdf2image import convert_from_path
from PIL import Image
from fuzzywuzzy import fuzz
from datetime import datetime
import json
import os
import logging
import re
from typing import Dict, Tuple, Optional
from pathlib import Path

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Configuration
OCR_CONFIDENCE_THRESHOLD = 0.75  # 75%
JSON_STORAGE_PATH = "./extracted_documents"
FUZZY_MATCH_THRESHOLD = 0.90  # 90% similarity for names
CURRENT_MONTH = datetime.now().strftime("%Y-%m")

# Create storage directory if it doesn't exist
Path(JSON_STORAGE_PATH).mkdir(parents=True, exist_ok=True)


# ============================================================================
# PART 1: ID CARD EXTRACTOR (Jordanian ID)
# ============================================================================

class JordanianIDExtractor:
    """Extract information from Jordanian Personal ID Card image"""
    
    REQUIRED_FIELDS = ["fullName", "nationalId"]
    OPTIONAL_FIELDS = ["expiryDate", "nationality"]
    
    def __init__(self, confidence_threshold: float = 0.75):
        self.confidence_threshold = confidence_threshold
    
    def extract(self, image: Image.Image) -> Dict:
        """
        Extract ID card information from image
        
        Args:
            image: PIL Image object
            
        Returns:
            {
                "status": "Valid" | "Failed",
                "extractedData": {...},
                "extractionConfidence": 0.75,
                "ocrConfidence": 0.95,
                "validationNotes": "..."
            }
        """
        logger.info("Starting Jordanian ID card extraction")
        
        try:
            # Step 1: Validate image
            validation = self._validate_image(image)
            if validation["status"] == "Failed":
                return validation
            
            # Step 2: Extract text using OCR
            extracted_text, ocr_confidence = self._extract_text_from_image(image)
            
            logger.info(f"OCR Confidence: {ocr_confidence}")
            
            # Step 3: Check if OCR confidence meets threshold
            if ocr_confidence < self.confidence_threshold:
                logger.warning(f"OCR confidence {ocr_confidence} below threshold {self.confidence_threshold}")
                return {
                    "status": "Failed",
                    "failureReason": "LowOCRConfidence",
                    "ocrConfidence": ocr_confidence,
                    "message": f"Image quality too low. OCR confidence: {ocr_confidence:.0%}. Please provide a clearer image.",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Step 4: Parse ID card data
            parsed_data = self._parse_id_card_data(extracted_text)
            
            # Step 5: Validate extracted data
            validation_status = self._validate_extracted_data(parsed_data)
            
            if validation_status["status"] == "Failed":
                return validation_status
            
            # Step 6: Calculate confidence score
            extraction_confidence = self._calculate_confidence(parsed_data, ocr_confidence)
            
            logger.info(f"ID Card extraction successful. Confidence: {extraction_confidence}")
            
            return {
                "status": "Valid",
                "extractedData": {
                    "fullName": parsed_data.get("fullName", ""),
                    "nationalId": parsed_data.get("nationalId", ""),
                    "expiryDate": parsed_data.get("expiryDate", ""),
                    "nationality": parsed_data.get("nationality", "Jordan"),
                    "documentType": "Jordanian Personal ID"
                },
                "extractionConfidence": round(extraction_confidence, 2),
                "ocrConfidence": round(ocr_confidence, 2),
                "extractedAt": datetime.now().isoformat(),
                "validationNotes": "Successfully extracted all required fields"
            }
        
        except Exception as e:
            logger.error(f"Error extracting ID card: {str(e)}")
            return {
                "status": "Error",
                "message": f"Failed to process ID card: {str(e)}",
                "extractedAt": datetime.now().isoformat()
            }
    
    def _validate_image(self, image: Image.Image) -> Dict:
        """Validate image before processing"""
        # Check image size
        if image.size[0] < 200 or image.size[1] < 200:
            return {
                "status": "Failed",
                "failureReason": "ImageTooSmall",
                "message": "Image resolution too low. Minimum 200x200 pixels required.",
                "extractedAt": datetime.now().isoformat()
            }
        
        # Check image format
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
        """Extract text from image using OCR"""
        try:
            # Enhance image for better OCR (optional but recommended)
            image = self._enhance_image(image)
            
            # Run Tesseract OCR
            extracted_text = pytesseract.image_to_string(image, lang='ara+eng')
            
            # Estimate confidence (Tesseract doesn't return direct confidence)
            # Estimate based on text length and quality
            confidence = self._estimate_confidence(extracted_text, len(extracted_text) > 100)
            
            return extracted_text, confidence
        
        except pytesseract.TesseractNotFoundError:
            logger.error("Tesseract not installed. Please install it from https://github.com/UB-Mannheim/tesseract/wiki")
            raise
        except Exception as e:
            logger.error(f"OCR extraction failed: {str(e)}")
            raise
    
    def _enhance_image(self, image: Image.Image) -> Image.Image:
        """Enhance image for better OCR results"""
        from PIL import ImageEnhance
        
        # Increase contrast
        enhancer = ImageEnhance.Contrast(image)
        image = enhancer.enhance(1.5)
        
        # Increase sharpness
        enhancer = ImageEnhance.Sharpness(image)
        image = enhancer.enhance(2.0)
        
        return image
    
    def _estimate_confidence(self, text: str, has_good_length: bool) -> float:
        """
        Estimate OCR confidence based on extracted text quality
        Real Tesseract returns this; we estimate for simplicity
        """
        if len(text) < 50:
            return 0.55
        elif len(text) < 100:
            return 0.70
        elif len(text) < 200:
            return 0.85
        else:
            return 0.95
    
    def _parse_id_card_data(self, extracted_text: str) -> Dict:
        """Parse ID card information from extracted text"""
        import re
        
        parsed = {}
        text = extracted_text.replace('\n', ' ').strip()
        
        # Extract National ID (Jordanian IDs are typically 10 digits)
        id_match = re.search(r'\b(\d{10})\b', text)
        if id_match:
            parsed["nationalId"] = id_match.group(1)
        
        # Extract name (usually after "Name:" or at beginning)
        # Look for Arabic or English names
        name_match = re.search(
            r'(?:name|الاسم|اسم)\s*:?\s*([A-Za-z\u0600-\u06FF\s]+?)(?=\d|\n|$)',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if name_match:
            parsed["fullName"] = name_match.group(1).strip()
        
        # Extract expiry date (YYYY-MM-DD or DD/MM/YYYY format)
        date_match = re.search(
            r'(?:expiry|expire|valid until|حتى|صلاحية)\s*:?\s*(\d{1,4}[/-]\d{1,2}[/-]\d{1,4})',
            text,
            re.IGNORECASE | re.UNICODE
        )
        if date_match:
            parsed["expiryDate"] = date_match.group(1)
        
        # Nationality (usually "Jordan" for Jordanian ID)
        parsed["nationality"] = "Jordan"
        
        logger.info(f"Parsed ID data: {list(parsed.keys())}")
        
        return parsed
    
    def _validate_extracted_data(self, parsed_data: Dict) -> Dict:
        """Validate that all required fields were extracted"""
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
                "message": f"Could not extract required fields: {', '.join(missing_fields)}. Please provide a clearer image.",
                "extractedAt": datetime.now().isoformat()
            }
        
        return {"status": "Valid"}
    
    def _calculate_confidence(self, parsed_data: Dict, ocr_confidence: float) -> float:
        """Calculate overall extraction confidence score"""
        # Start with OCR confidence
        confidence = ocr_confidence
        
        # Boost if all fields extracted
        fields_extracted = len([f for f in self.REQUIRED_FIELDS + self.OPTIONAL_FIELDS if parsed_data.get(f)])
        field_boost = (fields_extracted / len(self.REQUIRED_FIELDS + self.OPTIONAL_FIELDS)) * 0.1
        confidence = min(confidence + field_boost, 1.0)
        
        return confidence


# ============================================================================
# PART 2: SALARY STATEMENT EXTRACTOR (PDF)
# ============================================================================

class SalaryStatementExtractor:
    """Extract information from Salary Statement PDF"""
    
    REQUIRED_FIELDS = ["employeeName", "salaryMonth"]
    OPTIONAL_FIELDS = ["netSalary", "companyName"]
    
    def __init__(self, confidence_threshold: float = 0.75):
        self.confidence_threshold = confidence_threshold
    
    def extract(self, pdf_path: str) -> Dict:
        """
        Extract salary statement information from PDF
        
        Args:
            pdf_path: Path to PDF file
            
        Returns:
            {
                "status": "Valid" | "Failed",
                "extractedData": {...},
                "extractionConfidence": 0.75,
                "ocrConfidence": 0.95,
                "validationNotes": "..."
            }
        """
        logger.info(f"Starting salary statement extraction from {pdf_path}")
        
        try:
            # Step 1: Validate PDF file
            if not os.path.exists(pdf_path):
                return {
                    "status": "Failed",
                    "failureReason": "FileNotFound",
                    "message": f"PDF file not found: {pdf_path}",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Step 2: Convert PDF to images
            images, conversion_success = self._convert_pdf_to_images(pdf_path)
            
            if not conversion_success or not images:
                return {
                    "status": "Failed",
                    "failureReason": "PDFConversionFailed",
                    "message": "Unable to process PDF file. File may be corrupted.",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Step 3: Extract text from first page (primary document)
            extracted_text, ocr_confidence = self._extract_text_from_pdf(images[0])
            
            logger.info(f"OCR Confidence: {ocr_confidence}")
            
            # Step 4: Check OCR confidence threshold
            if ocr_confidence < self.confidence_threshold:
                logger.warning(f"OCR confidence {ocr_confidence} below threshold")
                return {
                    "status": "Failed",
                    "failureReason": "LowOCRConfidence",
                    "ocrConfidence": ocr_confidence,
                    "message": f"PDF quality too low. OCR confidence: {ocr_confidence:.0%}. Please provide a clearer document.",
                    "extractedAt": datetime.now().isoformat()
                }
            
            # Step 5: Parse salary data
            parsed_data = self._parse_salary_data(extracted_text)
            
            # Step 6: Validate extracted data
            validation_status = self._validate_extracted_data(parsed_data)
            
            if validation_status["status"] == "Failed":
                return validation_status
            
            # Step 7: Calculate confidence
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
            # Convert only first page (primary document)
            images = convert_from_path(pdf_path, first_page=1, last_page=1, dpi=300)
            return images, True
        except Exception as e:
            logger.error(f"PDF conversion failed: {str(e)}")
            return [], False
    
    def _extract_text_from_pdf(self, image: Image.Image) -> Tuple[str, float]:
        """Extract text from PDF image using OCR"""
        try:
            # Enhance image
            image = self._enhance_image(image)
            
            # Run OCR
            extracted_text = pytesseract.image_to_string(image, lang='ara+eng')
            
            # Estimate confidence
            confidence = self._estimate_confidence(extracted_text)
            
            return extracted_text, confidence
        
        except Exception as e:
            logger.error(f"Text extraction failed: {str(e)}")
            raise
    
    def _enhance_image(self, image: Image.Image) -> Image.Image:
        """Enhance PDF image for OCR"""
        from PIL import ImageEnhance
        
        # Convert to grayscale for better OCR
        if image.mode != 'L':
            image = image.convert('L')
        
        # Increase contrast
        enhancer = ImageEnhance.Contrast(image)
        image = enhancer.enhance(1.3)
        
        # Increase sharpness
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
        import re
        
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
        
        # Extract salary month (YYYY-MM format)
        # Look for patterns like "July 2024", "2024-07", "07/2024"
        month_match = re.search(
            r'(?:salary month|period|للشهر|الشهر)\s*:?\s*([A-Za-z]*\s*)?(\d{4})[/-](\d{1,2})|(\d{1,2})[/-](\d{4})',
            text,
            re.IGNORECASE
        )
        if month_match:
            if month_match.group(2):  # YYYY-MM or YYYY/MM format
                parsed["salaryMonth"] = f"{month_match.group(2)}-{month_match.group(3).zfill(2)}"
            elif month_match.group(4):  # MM-YYYY or MM/YYYY format
                parsed["salaryMonth"] = f"{month_match.group(5)}-{month_match.group(4).zfill(2)}"
        
        # Also try to extract from month names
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
        """
        Validate ID card and salary statement
        
        Args:
            id_card_data: Extracted ID card data
            salary_data: Extracted salary statement data
            expected_month: Expected salary month (YYYY-MM format)
            
        Returns:
            {
                "status": "Approved" | "Rejected",
                "nameVerification": {...},
                "dateVerification": {...},
                "overallStatus": "Approved" | "Rejected",
                "validatedAt": "..."
            }
        """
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
        
        # Normalize date format (YYYY-MM)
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
# USAGE EXAMPLE WITH FASTAPI
# ============================================================================

from fastapi import FastAPI, UploadFile, File, Form
from pydantic import BaseModel
import tempfile

app = FastAPI()


class ImageMetadata(BaseModel):
    user_id: int
    project_name: str


@app.post("/extract-and-validate")
async def extract_and_validate(
    id_card: UploadFile = File(..., description="Jordanian ID Card image"),
    salary_statement: UploadFile = File(..., description="Salary Statement PDF"),
    metadata_json: str = Form(..., description="JSON metadata"),
):
    """
    Extract and validate ID Card and Salary Statement
    
    Args:
        id_card: Image file (JPG, PNG)
        salary_statement: PDF file
        metadata_json: JSON string with user_id and project_name
    
    Returns:
        {
            "status": "Approved" | "Rejected",
            "extraction": {...},
            "validation": {...},
            "storage": {...}
        }
    """
    
    try:
        # Parse metadata
        metadata_dict = json.loads(metadata_json)
        metadata = ImageMetadata(**metadata_dict)
        
        # Read and process ID Card image
        id_card_bytes = await id_card.read()
        id_card_image = Image.open(io.BytesIO(id_card_bytes))
        
        # Extract ID Card
        id_extractor = JordanianIDExtractor(confidence_threshold=0.75)
        id_extraction = id_extractor.extract(id_card_image)
        
        # Read and process Salary Statement PDF
        salary_bytes = await salary_statement.read()
        
        # Save PDF to temporary file (pytesseract needs file path)
        with tempfile.NamedTemporaryFile(delete=False, suffix=".pdf") as tmp_file:
            tmp_file.write(salary_bytes)
            tmp_pdf_path = tmp_file.name
        
        try:
            # Extract Salary Statement
            salary_extractor = SalaryStatementExtractor(confidence_threshold=0.75)
            salary_extraction = salary_extractor.extract(tmp_pdf_path)
        
        finally:
            # Clean up temporary file
            os.unlink(tmp_pdf_path)
        
        # Validate documents
        validator = DocumentValidator(fuzzy_threshold=0.90)
        validation_result = validator.validate(id_extraction, salary_extraction)
        
        # Store results
        storage = DocumentStorage()
        save_result = storage.save_extraction(
            user_id=metadata.user_id,
            project_name=metadata.project_name,
            id_card_extraction=id_extraction,
            salary_extraction=salary_extraction,
            validation_result=validation_result
        )
        
        return {
            "status": validation_result.get("status"),
            "extraction": {
                "idCard": id_extraction,
                "salaryStatement": salary_extraction
            },
            "validation": validation_result,
            "storage": save_result
        }
    
    except Exception as e:
        logger.error(f"Error processing documents: {str(e)}")
        return {
            "status": "Error",
            "message": str(e)
        }


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)