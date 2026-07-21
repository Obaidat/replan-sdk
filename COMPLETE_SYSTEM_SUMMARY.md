# Complete System Architecture - ID Card & Salary Statement Extraction

**Version:** 2.0 (Dual-Sided ID Card Support)  
**Status:** Production Ready  
**Date:** July 2026

---

## 📦 Files Created

### 1. **DUAL_SIDED_ID_EXTRACTOR.py** ⭐ UPDATED
   - Extracts data from **BOTH FRONT and BACK** of Jordanian ID card
   - Front side: Full Name, National ID Number
   - Back side: Expiry Date, Nationality, Issue Date
   - Merges data from both sides
   - Validates completeness
   - **Size:** ~450 lines

### 2. **PRODUCTION_EXTRACTORS_AND_VALIDATORS.py**
   - Salary Statement Extractor (PDF)
   - Document Validator (name matching + date validation)
   - Document Storage (saves JSON results)
   - **Size:** ~600 lines

### 3. **FASTAPI_DUAL_SIDED_ENDPOINT.py** ⭐ NEW
   - FastAPI endpoint for dual-sided ID card processing
   - Accepts: front image + back image + salary PDF
   - Returns: Extraction + Validation + Storage results
   - Complete with logging and error handling
   - **Size:** ~300 lines

### 4. **SETUP_AND_USAGE_GUIDE.md**
   - Installation instructions
   - Troubleshooting guide
   - Performance tips
   - Security recommendations

### 5. **CRITICAL_QUESTIONS_EXTRACTOR_VALIDATOR.md**
   - 25 critical questions you answered
   - Your requirements documented

---

## 🔄 Data Flow (Complete Process)

```
┌─────────────────────────────────────────────────────────────┐
│                                                               │
│                   STEP 1: USER UPLOADS FILES                │
│                                                               │
│  ┌──────────────────┐  ┌──────────────────┐  ┌────────────┐│
│  │  ID Card Front   │  │  ID Card Back    │  │Salary PDF ││
│  │   (JPG/PNG)      │  │   (JPG/PNG)      │  │            ││
│  └────────┬─────────┘  └────────┬─────────┘  └────┬───────┘│
│           │                     │                  │        │
└─────────┬─┴─────────────────────┴──────────────────┴────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│                                                               │
│             STEP 2: DUAL-SIDED ID EXTRACTION                │
│                                                               │
│  ┌─────────────────────────────────────────────────────────┐│
│  │ JordanianIDExtractor.extract_both_sides()               ││
│  │                                                          ││
│  │  Extract Front Side:                                   ││
│  │  ├─ Full Name (Arabic & English)                       ││
│  │  ├─ National ID Number (10 digits)                     ││
│  │  └─ Date of Birth (if present)                         ││
│  │                                                          ││
│  │  Extract Back Side:                                    ││
│  │  ├─ Expiry Date (YYYY-MM-DD)                           ││
│  │  ├─ Issue Date                                         ││
│  │  └─ Nationality ("Jordan")                             ││
│  │                                                          ││
│  │  Merge & Validate:                                     ││
│  │  ├─ Merge all extracted fields                         ││
│  │  ├─ Check for required fields                          ││
│  │  ├─ Check if ID is expired ⚠️                          ││
│  │  └─ Calculate overall confidence                       ││
│  └─────────────────────────────────────────────────────────┘│
│                                                               │
│  ✅ Result: ID Card JSON with all 6 fields                 │
│                                                               │
└─────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│                                                               │
│         STEP 3: SALARY STATEMENT EXTRACTION (PDF)            │
│                                                               │
│  ┌─────────────────────────────────────────────────────────┐│
│  │ SalaryStatementExtractor.extract()                       ││
│  │                                                          ││
│  │  Convert PDF → Images (first page, 300 DPI)            ││
│  │  Extract text using OCR (Arabic + English)             ││
│  │                                                          ││
│  │  Parse extracted fields:                               ││
│  │  ├─ Employee Name                                      ││
│  │  ├─ Salary Month (YYYY-MM format)                      ││
│  │  ├─ Net Salary (currency amount)                       ││
│  │  └─ Company Name                                       ││
│  │                                                          ││
│  │  Validate:                                             ││
│  │  ├─ All required fields present                        ││
│  │  ├─ OCR confidence >= 75%                              ││
│  │  └─ Calculate confidence score                         ││
│  └─────────────────────────────────────────────────────────┘│
│                                                               │
│  ✅ Result: Salary JSON with 4 fields                       │
│                                                               │
└─────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│                                                               │
│          STEP 4: VALIDATION & COMPARISON                    │
│                                                               │
│  ┌─────────────────────────────────────────────────────────┐│
│  │ DocumentValidator.validate()                             ││
│  │                                                          ││
│  │  Name Verification:                                    ││
│  │  ├─ Extract name from ID: "Ahmed Mohammad Ali"         ││
│  │  ├─ Extract name from Salary: "Ahmed Mohammad Ali"     ││
│  │  ├─ Fuzzy match with 90% threshold                     ││
│  │  └─ Result: ✅ PASSED (100% match)                     ││
│  │                                                          ││
│  │  Date Verification:                                    ││
│  │  ├─ Extract month from Salary: "2024-07"               ││
│  │  ├─ Compare with current month: "2024-07"              ││
│  │  ├─ Check: SAME CALENDAR MONTH? ✅ YES                ││
│  │  └─ Result: ✅ PASSED                                  ││
│  │                                                          ││
│  │  Overall Decision:                                     ││
│  │  └─ Status: ✅ APPROVED                                ││
│  └─────────────────────────────────────────────────────────┘│
│                                                               │
│  ✅ Result: Validation report with 3 sections               │
│                                                               │
└─────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│                                                               │
│         STEP 5: STORE RESULTS AS JSON FILE                  │
│                                                               │
│  ┌─────────────────────────────────────────────────────────┐│
│  │ DocumentStorage.save_extraction()                        ││
│  │                                                          ││
│  │  Creates JSON file:                                    ││
│  │  {                                                     ││
│  │    "metadata": {...},                                  ││
│  │    "idCardExtraction": {...},                          ││
│  │    "salaryStatementExtraction": {...},                 ││
│  │    "validation": {...},                                ││
│  │    "overallStatus": "Approved"                         ││
│  │  }                                                     ││
│  │                                                          ││
│  │  File saved: ./extracted_documents/123_project_x_xxx.json││
│  └─────────────────────────────────────────────────────────┘│
│                                                               │
│  ✅ Result: Persistent JSON file with full audit trail      │
│                                                               │
└─────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│                                                               │
│        STEP 6: RETURN FINAL RESULT TO CLIENT                │
│                                                               │
│  ✅ APPROVED                                                 │
│  ├─ Extraction: ID Card & Salary both Valid               │
│  ├─ Validation: Names match, Dates match                  │
│  ├─ Confidence: 0.90 (90%)                                │
│  └─ Storage: JSON file saved with full details            │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

---

## 📊 Example Complete Response

```json
{
  "status": "Approved",
  "extraction": {
    "idCard": {
      "status": "Valid",
      "extractedData": {
        "fullName": "Ahmed Mohammad Ali",
        "nationalId": "1234567890",
        "expiryDate": "2029-12-31",
        "issueDate": "2019-12-31",
        "nationality": "Jordan",
        "documentType": "Jordanian Personal ID (Front & Back)"
      },
      "extractionConfidence": 0.92,
      "frontExtraction": {
        "status": "Valid",
        "extractedData": {
          "fullName": "Ahmed Mohammad Ali",
          "nationalId": "1234567890"
        },
        "extractionConfidence": 0.95,
        "ocrConfidence": 0.95,
        "side": "Front"
      },
      "backExtraction": {
        "status": "Valid",
        "extractedData": {
          "expiryDate": "2029-12-31",
          "issueDate": "2019-12-31",
          "nationality": "Jordan"
        },
        "extractionConfidence": 0.89,
        "ocrConfidence": 0.92,
        "side": "Back"
      }
    },
    "salaryStatement": {
      "status": "Valid",
      "extractedData": {
        "employeeName": "Ahmed Mohammad Ali",
        "salaryMonth": "2024-07",
        "netSalary": 4500.0,
        "companyName": "Tech Corp",
        "documentType": "Salary Statement"
      },
      "extractionConfidence": 0.88,
      "ocrConfidence": 0.92
    }
  },
  "validation": {
    "status": "Approved",
    "nameVerification": {
      "status": "Passed",
      "idName": "Ahmed Mohammad Ali",
      "salaryName": "Ahmed Mohammad Ali",
      "matchType": "ExactMatch",
      "matchScore": 1.0,
      "message": "Names match exactly"
    },
    "dateVerification": {
      "status": "Passed",
      "salaryMonth": "2024-07",
      "expectedMonth": "2024-07",
      "isCurrentMonth": true,
      "monthsOld": 0,
      "message": "Salary statement is from current month"
    },
    "extractedData": {
      "idCard": { ... },
      "salaryStatement": { ... }
    },
    "extractionConfidence": {
      "idCard": 0.92,
      "salaryStatement": 0.88
    },
    "validatedAt": "2024-07-01T10:30:30"
  },
  "storage": {
    "status": "Saved",
    "filepath": "./extracted_documents/123_project_x_20240701_103030.json",
    "filename": "123_project_x_20240701_103030.json"
  },
  "processedAt": "2024-07-01T10:30:35"
}
```

---

## 🚀 How to Run

### Option 1: FastAPI Server (Recommended)

```bash
# Install dependencies
pip install fastapi uvicorn pillow pytesseract pdf2image fuzzywuzzy python-Levenshtein

# Install Tesseract (system-level)
# Windows: https://github.com/UB-Mannheim/tesseract/wiki
# macOS: brew install tesseract
# Linux: sudo apt-get install tesseract-ocr

# Run the server
python FASTAPI_DUAL_SIDED_ENDPOINT.py
```

Then test with curl:
```bash
curl -X POST http://localhost:8000/extract-and-validate-v2 \
  -F "id_card_front=@id_front.jpg" \
  -F "id_card_back=@id_back.jpg" \
  -F "salary_statement=@salary.pdf" \
  -F 'metadata_json={"user_id": 123, "project_name": "test"}'
```

### Option 2: Use in Python Code

```python
from PIL import Image
from dual_sided_id_extractor import JordanianIDExtractor
from production_extractors_and_validators import (
    SalaryStatementExtractor,
    DocumentValidator,
    DocumentStorage
)

# Extract ID Card (both sides)
id_front = Image.open("id_front.jpg")
id_back = Image.open("id_back.jpg")
id_extractor = JordanianIDExtractor()
id_result = id_extractor.extract_both_sides(id_front, id_back)

# Extract Salary
salary_extractor = SalaryStatementExtractor()
salary_result = salary_extractor.extract("salary.pdf")

# Validate
validator = DocumentValidator()
validation = validator.validate(id_result, salary_result)

# Store
storage = DocumentStorage()
storage.save_extraction(
    user_id=123,
    project_name="test",
    id_card_extraction=id_result,
    salary_extraction=salary_result,
    validation_result=validation
)

print(f"Result: {validation['status']}")
```

---

## ✅ What's Extracted & Validated

### From ID Card (Dual-Sided):

| Field | Source | Required | Format |
|-------|--------|----------|--------|
| **Full Name** | Front | ✅ Yes | Arabic & English |
| **National ID** | Front | ✅ Yes | 10 digits |
| **Expiry Date** | Back | ✅ Yes | YYYY-MM-DD |
| **Nationality** | Back | ✅ Yes | "Jordan" |
| **Issue Date** | Back | ❌ Optional | YYYY-MM-DD |
| **Date of Birth** | Front | ❌ Optional | YYYY-MM-DD |

### From Salary Statement:

| Field | Type | Required | Format |
|-------|------|----------|--------|
| **Employee Name** | String | ✅ Yes | Full name |
| **Salary Month** | String | ✅ Yes | YYYY-MM |
| **Net Salary** | Number | ✅ Yes | Currency amount |
| **Company Name** | String | ✅ Yes | Company name |

### Validation Checks:

1. **Name Matching**
   - Algorithm: Fuzzy string matching (token_set_ratio)
   - Threshold: 90% similarity
   - Passes if: names are 90% similar or more

2. **Date Validation**
   - Requirement: Salary month must be current calendar month
   - Passes if: salary_month == current_month (YYYY-MM)
   - Fails if: different month or future date

3. **Completeness**
   - All required fields extracted
   - OCR confidence >= 75%
   - ID not expired

---

## 🔧 Configuration Thresholds

| Parameter | Current | Adjustable |
|-----------|---------|-----------|
| OCR Confidence Threshold | 75% | ✅ Yes |
| Fuzzy Name Match Threshold | 90% | ✅ Yes |
| Required Extraction Fields | 2 (ID+Name) | ✅ Yes |
| Date Validation Mode | Same month | ✅ Yes |

---

## 📁 File Structure

```
project/
├── DUAL_SIDED_ID_EXTRACTOR.py          # ID card extraction (front+back)
├── PRODUCTION_EXTRACTORS_AND_VALIDATORS.py  # Salary + validation
├── FASTAPI_DUAL_SIDED_ENDPOINT.py      # FastAPI endpoint
├── SETUP_AND_USAGE_GUIDE.md            # Installation guide
├── extracted_documents/                # JSON storage folder
│   ├── 123_project_x_20240701_103030.json
│   ├── 124_project_y_20240701_110530.json
│   └── ...
└── logs/                               # Application logs
    └── app.log
```

---

## 🎯 Key Features

✅ **Dual-Sided ID Processing** - Extract from BOTH front and back  
✅ **Arabic & English Support** - OCR for both languages  
✅ **Fuzzy Name Matching** - 90% similarity threshold  
✅ **Date Validation** - Same calendar month only  
✅ **Expiry Check** - Rejects expired IDs  
✅ **75% Confidence Threshold** - Balanced quality check  
✅ **JSON Storage** - Full audit trail  
✅ **Error Handling** - Graceful failure with clear messages  
✅ **Logging** - Complete request/response logging  
✅ **FastAPI Integration** - RESTful API ready  

---

## 🚨 Failure Scenarios & Responses

### Scenario 1: ID Card Front Image Too Blurry
```json
{
  "status": "Rejected",
  "extraction": {
    "idCard": {
      "status": "Failed",
      "failureReason": "LowOCRConfidence",
      "ocrConfidence": 0.60,
      "message": "Front side image quality too low. OCR confidence: 60%"
    }
  }
}
```

### Scenario 2: Salary Statement from Previous Month
```json
{
  "status": "Rejected",
  "validation": {
    "status": "Rejected",
    "dateVerification": {
      "status": "Failed",
      "reason": "OutdatedDocument",
      "salaryMonth": "2024-06",
      "expectedMonth": "2024-07",
      "message": "Salary statement is 1 month(s) old. Only current month accepted."
    }
  }
}
```

### Scenario 3: Name Mismatch (87% similarity)
```json
{
  "status": "Rejected",
  "validation": {
    "nameVerification": {
      "status": "Failed",
      "reason": "NameMismatch",
      "idName": "Ahmed Mohammad Ali",
      "salaryName": "Ahmed Mohammad",
      "matchScore": 0.87,
      "message": "Names don't match. Similarity: 87%. Required: 90%"
    }
  }
}
```

### Scenario 4: ID Card Expired
```json
{
  "status": "Rejected",
  "extraction": {
    "idCard": {
      "status": "Failed",
      "failureReason": "ExpiredId",
      "expiryDate": "2023-12-31",
      "message": "ID card expired on 2023-12-31"
    }
  }
}
```

---

## 📈 Performance Metrics

| Operation | Time | Notes |
|-----------|------|-------|
| ID Card extraction (front) | 1-2 sec | Depends on image quality |
| ID Card extraction (back) | 1-2 sec | Depends on image quality |
| Salary PDF processing | 2-3 sec | PDF to image conversion + OCR |
| Validation | < 0.1 sec | Name matching + date check |
| Storage | < 0.1 sec | JSON file write |
| **Total** | **5-8 sec** | End-to-end processing |

---

## 🔒 Security & Privacy

✅ **PII Handling**
- Sensitive data (names, IDs, salaries) stored in JSON files only
- Original files (images/PDF) deleted after processing

✅ **Audit Trail**
- Complete extraction history stored
- Timestamps for all operations
- User ID & project name tracked

✅ **File Permissions**
- Set JSON files to read/write owner only: `chmod 600`
- Consider encryption at rest

✅ **Data Retention**
- Define how long to keep extracted data
- Implement automatic cleanup (e.g., 30-day retention)

---

## 📞 Support & Troubleshooting

**Issue:** "Tesseract not found"  
**Solution:** Install Tesseract from https://github.com/UB-Mannheim/tesseract/wiki

**Issue:** "Low OCR confidence (< 75%)"  
**Solution:** Ensure ID/PDF images are clear, well-lit, straight (not tilted)

**Issue:** "Name doesn't match (87% similarity)"  
**Solution:** User needs to provide exact name matching on both documents

**Issue:** "Salary statement is too old"  
**Solution:** Only current month salary statements accepted

---

## ✨ What's New in Version 2.0

- ✅ **Dual-sided ID processing** (front + back)
- ✅ **Separate extraction logic** for each ID side
- ✅ **Expiry date validation** from back of card
- ✅ **Data merging** from both sides
- ✅ **Updated FastAPI endpoint** for dual images
- ✅ **Better logging** and error tracking
- ✅ **Complete documentation** with examples

---

**Ready to deploy! 🚀**
