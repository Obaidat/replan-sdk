"""
Updated FastAPI Endpoint - Dual-Sided ID Card Extraction
Handles front and back ID card images + Salary Statement PDF
"""

from fastapi import FastAPI, UploadFile, File, Form
from pydantic import BaseModel
from PIL import Image
import io
import json
import tempfile
import os
import logging
from datetime import datetime

# Import the updated dual-sided extractor
from dual_sided_id_extractor import JordanianIDExtractor
from production_extractors_and_validators import (
    SalaryStatementExtractor,
    DocumentValidator,
    DocumentStorage
)

app = FastAPI(
    title="ID Card & Salary Statement Extractor",
    description="Extract and validate Jordanian ID cards (dual-sided) and salary statements",
    version="2.0"
)

logger = logging.getLogger(__name__)
logging.basicConfig(level=logging.INFO)


class DocumentMetadata(BaseModel):
    user_id: int
    project_name: str
    description: str = ""


@app.post("/extract-and-validate-v2")
async def extract_and_validate_dual_sided(
    id_card_front: UploadFile = File(..., description="Jordanian ID Card - Front side (JPG, PNG)"),
    id_card_back: UploadFile = File(..., description="Jordanian ID Card - Back side (JPG, PNG)"),
    salary_statement: UploadFile = File(..., description="Salary Statement PDF"),
    metadata_json: str = Form(..., description="JSON metadata: {\"user_id\": int, \"project_name\": str}")
):
    """
    Extract and validate dual-sided Jordanian ID card + Salary Statement
    
    Parameters:
    -----------
    id_card_front : UploadFile
        Front side of Jordanian ID card (contains name, national ID)
    
    id_card_back : UploadFile
        Back side of Jordanian ID card (contains expiry date, nationality)
    
    salary_statement : UploadFile
        Salary Statement PDF file
    
    metadata_json : str
        JSON string with metadata:
        {
            "user_id": 123,
            "project_name": "project_x",
            "description": "Optional description"
        }
    
    Returns:
    --------
    {
        "status": "Approved" | "Rejected" | "Error",
        "extraction": {
            "idCard": {...},
            "salaryStatement": {...}
        },
        "validation": {...},
        "storage": {...}
    }
    
    Example Usage:
    ---------------
    curl -X POST http://localhost:8000/extract-and-validate-v2 \\
      -F "id_card_front=@id_front.jpg" \\
      -F "id_card_back=@id_back.jpg" \\
      -F "salary_statement=@salary.pdf" \\
      -F 'metadata_json={"user_id": 123, "project_name": "test_project"}'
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
        # STEP 1: Read and extract ID Card (Front & Back)
        # =====================================================================
        
        logger.info("Step 1: Reading ID Card images...")
        
        try:
            # Read front image
            id_front_bytes = await id_card_front.read()
            id_front_image = Image.open(io.BytesIO(id_front_bytes))
            logger.info(f"Front image loaded: {id_front_image.size}, mode: {id_front_image.mode}")
            
            # Read back image
            id_back_bytes = await id_card_back.read()
            id_back_image = Image.open(io.BytesIO(id_back_bytes))
            logger.info(f"Back image loaded: {id_back_image.size}, mode: {id_back_image.mode}")
        
        except Exception as e:
            logger.error(f"Failed to load ID card images: {str(e)}")
            return {
                "status": "Error",
                "message": f"Failed to process ID card images: {str(e)}"
            }
        
        # Extract from both sides
        logger.info("Step 2: Extracting ID Card data from front and back...")
        
        id_extractor = JordanianIDExtractor(confidence_threshold=0.75)
        id_extraction = id_extractor.extract_both_sides(id_front_image, id_back_image)
        
        logger.info(f"ID Card Extraction Status: {id_extraction['status']}")
        
        if id_extraction['status'] != "Valid":
            logger.error(f"ID Card extraction failed: {id_extraction.get('failureReason')}")
            
            # Save failed extraction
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
        # STEP 2: Read and extract Salary Statement PDF
        # =====================================================================
        
        logger.info("Step 3: Reading Salary Statement PDF...")
        
        salary_bytes = await salary_statement.read()
        
        # Save PDF to temporary file (pytesseract needs file path)
        temp_pdf_path = None
        try:
            with tempfile.NamedTemporaryFile(delete=False, suffix=".pdf") as tmp_file:
                tmp_file.write(salary_bytes)
                temp_pdf_path = tmp_file.name
            
            logger.info(f"Salary Statement saved to temp file: {temp_pdf_path}")
            
            # Extract salary statement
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
            # Always clean up temporary file
            if temp_pdf_path and os.path.exists(temp_pdf_path):
                os.unlink(temp_pdf_path)
                logger.info("Temporary PDF file deleted")
        
        # =====================================================================
        # STEP 3: Validate both documents
        # =====================================================================
        
        logger.info("Step 5: Validating extracted data...")
        
        validator = DocumentValidator(fuzzy_threshold=0.90)
        validation_result = validator.validate(id_extraction, salary_extraction)
        
        logger.info(f"Validation Result: {validation_result['status']}")
        
        # =====================================================================
        # STEP 4: Store all results
        # =====================================================================
        
        logger.info("Step 6: Storing extraction and validation results...")
        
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
        # RETURN FINAL RESULT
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


# ============================================================================
# HEALTH CHECK ENDPOINT
# ============================================================================

@app.get("/health")
async def health_check():
    """Health check endpoint"""
    return {
        "status": "healthy",
        "timestamp": datetime.now().isoformat(),
        "version": "2.0"
    }


# ============================================================================
# DOCUMENTATION ENDPOINT
# ============================================================================

@app.get("/docs-example")
async def documentation():
    """Example usage documentation"""
    return {
        "title": "Jordanian ID Card & Salary Statement Extraction API",
        "version": "2.0",
        "endpoint": "/extract-and-validate-v2",
        "method": "POST",
        "description": "Extract and validate dual-sided Jordanian ID cards and salary statements",
        "parameters": {
            "id_card_front": "Image file (JPG/PNG) - Front side of ID card",
            "id_card_back": "Image file (JPG/PNG) - Back side of ID card",
            "salary_statement": "PDF file - Salary statement",
            "metadata_json": "JSON string with user_id and project_name"
        },
        "example_curl": """
curl -X POST http://localhost:8000/extract-and-validate-v2 \\
  -F "id_card_front=@id_card_front.jpg" \\
  -F "id_card_back=@id_card_back.jpg" \\
  -F "salary_statement=@salary_statement.pdf" \\
  -F 'metadata_json={"user_id": 123, "project_name": "project_x"}'
        """,
        "response_example": {
            "status": "Approved",
            "extraction": {
                "idCard": {
                    "status": "Valid",
                    "extractedData": {
                        "fullName": "Ahmed Mohammad Ali",
                        "nationalId": "1234567890",
                        "expiryDate": "2029-12-31",
                        "nationality": "Jordan",
                        "documentType": "Jordanian Personal ID (Front & Back)"
                    },
                    "extractionConfidence": 0.92
                },
                "salaryStatement": {
                    "status": "Valid",
                    "extractedData": {
                        "employeeName": "Ahmed Mohammad Ali",
                        "salaryMonth": "2024-07",
                        "netSalary": 4500.0,
                        "companyName": "Tech Corp"
                    },
                    "extractionConfidence": 0.88
                }
            },
            "validation": {
                "status": "Approved",
                "nameVerification": {
                    "status": "Passed",
                    "matchScore": 1.0,
                    "message": "Names match exactly"
                },
                "dateVerification": {
                    "status": "Passed",
                    "isCurrentMonth": True,
                    "message": "Salary statement is from current month"
                }
            },
            "storage": {
                "status": "Saved",
                "filepath": "./extracted_documents/123_project_x_20240701_103030.json"
            }
        }
    }


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
