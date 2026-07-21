"""
Mock Jordanian ID Card Image Generator
Creates realistic sample Jordanian ID card images for testing
"""

from PIL import Image, ImageDraw, ImageFont, ImageFilter
import os
from datetime import datetime, timedelta

# Create output directory
TEST_ID_DIR = "./test_id_cards"
os.makedirs(TEST_ID_DIR, exist_ok=True)


def create_id_card_front(
    full_name: str,
    national_id: str,
    date_of_birth: str = "1990-05-15",
    filename: str = None
) -> str:
    """
    Create a mock Jordanian ID card FRONT image
    
    Args:
        full_name: Full name of person
        national_id: 10-digit national ID
        date_of_birth: Date of birth (YYYY-MM-DD)
        filename: Output filename
    
    Returns:
        Path to created image
    """
    
    if filename is None:
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        filename = f"id_card_front_{national_id}_{timestamp}.png"
    
    filepath = os.path.join(TEST_ID_DIR, filename)
    
    # Create image (ID card size: approximately 3.4 x 2.16 inches at 300 DPI)
    width, height = 1020, 648  # 3.4" x 2.16" at 300 DPI
    
    # Create base image with gradient background
    image = Image.new('RGB', (width, height), color=(20, 60, 100))  # Dark blue background
    draw = ImageDraw.Draw(image, 'RGBA')
    
    # Add decorative border
    border_color = (200, 150, 50)  # Gold color
    draw.rectangle([5, 5, width-5, height-5], outline=border_color, width=3)
    draw.rectangle([15, 15, width-15, height-15], outline=border_color, width=1)
    
    # Try to use default font, fallback to basic font if not available
    try:
        title_font = ImageFont.truetype("arial.ttf", 24)
        label_font = ImageFont.truetype("arial.ttf", 16)
        value_font = ImageFont.truetype("arial.ttf", 18)
        small_font = ImageFont.truetype("arial.ttf", 12)
    except:
        title_font = ImageFont.load_default()
        label_font = ImageFont.load_default()
        value_font = ImageFont.load_default()
        small_font = ImageFont.load_default()
    
    # White text for contrast
    white = (255, 255, 255)
    gold = (200, 150, 50)
    
    y_position = 30
    
    # Title
    draw.text((width//2, y_position), "JORDAN", font=title_font, fill=white, anchor="mm")
    y_position += 40
    
    # Header
    draw.text((width//2, y_position), "NATIONAL ID", font=label_font, fill=gold, anchor="mm")
    y_position += 35
    
    # Draw a placeholder photo area (left side)
    photo_x, photo_y = 50, y_position
    photo_w, photo_h = 120, 160
    draw.rectangle([photo_x, photo_y, photo_x + photo_w, photo_y + photo_h], 
                   fill=(100, 100, 100), outline=gold, width=2)
    draw.text((photo_x + photo_w//2, photo_y + photo_h//2), "PHOTO", 
             font=label_font, fill=(150, 150, 150), anchor="mm")
    
    # Personal Information (right side of photo)
    info_x = photo_x + photo_w + 40
    info_y = y_position + 20
    
    # Name Label
    draw.text((info_x, info_y), "Name:", font=label_font, fill=gold)
    draw.text((info_x + 150, info_y), full_name, font=value_font, fill=white)
    info_y += 35
    
    # ID Label
    draw.text((info_x, info_y), "ID No:", font=label_font, fill=gold)
    draw.text((info_x + 150, info_y), national_id, font=value_font, fill=white)
    info_y += 35
    
    # Date of Birth Label
    draw.text((info_x, info_y), "DOB:", font=label_font, fill=gold)
    draw.text((info_x + 150, info_y), date_of_birth, font=value_font, fill=white)
    info_y += 35
    
    # Signature area
    draw.text((info_x, info_y), "Signature:", font=label_font, fill=gold)
    draw.line([info_x + 150, info_y + 5, info_x + 280, info_y + 5], fill=white, width=1)
    
    # Footer with issue info
    footer_y = height - 40
    draw.text((width//2, footer_y), "FRONT SIDE", font=small_font, fill=gold, anchor="mm")
    draw.text((width//2, footer_y + 20), "Valid for 10 years", font=small_font, fill=(200, 200, 200), anchor="mm")
    
    # Add security pattern (subtle background pattern)
    for i in range(0, width, 40):
        draw.line([(i, 0), (i, height)], fill=(30, 80, 120), width=1)
    
    # Save image
    image.save(filepath)
    print(f"   ✅ Created: {filepath}")
    
    return filepath


def create_id_card_back(
    national_id: str,
    issue_date: str = "2019-12-31",
    expiry_date: str = "2029-12-31",
    nationality: str = "Jordan",
    filename: str = None
) -> str:
    """
    Create a mock Jordanian ID card BACK image
    
    Args:
        national_id: 10-digit national ID
        issue_date: Issue date (YYYY-MM-DD)
        expiry_date: Expiry date (YYYY-MM-DD)
        nationality: Nationality
        filename: Output filename
    
    Returns:
        Path to created image
    """
    
    if filename is None:
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        filename = f"id_card_back_{national_id}_{timestamp}.png"
    
    filepath = os.path.join(TEST_ID_DIR, filename)
    
    # Create image
    width, height = 1020, 648
    image = Image.new('RGB', (width, height), color=(30, 70, 110))  # Slightly lighter blue
    draw = ImageDraw.Draw(image, 'RGBA')
    
    # Add decorative border
    border_color = (200, 150, 50)
    draw.rectangle([5, 5, width-5, height-5], outline=border_color, width=3)
    draw.rectangle([15, 15, width-15, height-15], outline=border_color, width=1)
    
    # Fonts
    try:
        title_font = ImageFont.truetype("arial.ttf", 24)
        label_font = ImageFont.truetype("arial.ttf", 16)
        value_font = ImageFont.truetype("arial.ttf", 18)
        small_font = ImageFont.truetype("arial.ttf", 12)
    except:
        title_font = ImageFont.load_default()
        label_font = ImageFont.load_default()
        value_font = ImageFont.load_default()
        small_font = ImageFont.load_default()
    
    white = (255, 255, 255)
    gold = (200, 150, 50)
    
    y_position = 30
    
    # Title
    draw.text((width//2, y_position), "JORDAN", font=title_font, fill=white, anchor="mm")
    y_position += 40
    
    # Header
    draw.text((width//2, y_position), "NATIONAL ID - BACK SIDE", font=label_font, fill=gold, anchor="mm")
    y_position += 50
    
    # Create a two-column layout
    left_x = 80
    right_x = width // 2 + 40
    current_y = y_position
    
    # ===== LEFT COLUMN =====
    
    # National ID
    draw.text((left_x, current_y), "National ID:", font=label_font, fill=gold)
    draw.text((left_x, current_y + 25), national_id, font=value_font, fill=white)
    current_y += 70
    
    # Issue Date
    draw.text((left_x, current_y), "Issue Date:", font=label_font, fill=gold)
    draw.text((left_x, current_y + 25), issue_date, font=value_font, fill=white)
    current_y += 70
    
    # Nationality
    draw.text((left_x, current_y), "Nationality:", font=label_font, fill=gold)
    draw.text((left_x, current_y + 25), nationality, font=value_font, fill=white)
    current_y += 70
    
    # ===== RIGHT COLUMN =====
    
    current_y = y_position
    
    # Expiry Date (HIGHLIGHTED)
    draw.rectangle([right_x - 20, current_y - 10, right_x + 280, current_y + 60],
                   fill=(200, 50, 50, 100), outline=gold, width=2)
    draw.text((right_x, current_y), "EXPIRY DATE:", font=label_font, fill=gold)
    draw.text((right_x, current_y + 25), expiry_date, font=value_font, fill=white)
    current_y += 80
    
    draw.text((right_x, current_y), "Status: VALID", font=label_font, fill=(100, 255, 100))
    
    # Footer
    footer_y = height - 60
    draw.text((width//2, footer_y), "SECURITY FEATURES:", font=small_font, fill=gold, anchor="mm")
    draw.text((width//2, footer_y + 20), "Hologram • UV Ink • Microprinting", font=small_font, fill=(200, 200, 200), anchor="mm")
    draw.text((width//2, footer_y + 40), "BACK SIDE", font=small_font, fill=gold, anchor="mm")
    
    # Add security pattern
    for i in range(0, width, 40):
        draw.line([(i, 0), (i, height)], fill=(40, 90, 140), width=1)
    
    # Save image
    image.save(filepath)
    print(f"   ✅ Created: {filepath}")
    
    return filepath


def generate_test_id_cards():
    """Generate multiple test ID card pairs"""
    
    print("\n" + "="*80)
    print("GENERATING MOCK JORDANIAN ID CARD IMAGES")
    print("="*80 + "\n")
    
    # Test Case 1: Valid ID for Ahmed Mohammad Ali
    print("1. Creating ID card for Ahmed Mohammad Ali (MAIN TEST)...")
    print("   Front side (Name + ID)...")
    front1 = create_id_card_front(
        full_name="Ahmed Mohammad Ali",
        national_id="1234567890",
        date_of_birth="1990-05-15",
        filename="id_card_front_ahmed_mohammad_ali.png"
    )
    print("   Back side (Expiry + Nationality)...")
    back1 = create_id_card_back(
        national_id="1234567890",
        issue_date="2019-12-31",
        expiry_date="2029-12-31",
        nationality="Jordan",
        filename="id_card_back_ahmed_mohammad_ali.png"
    )
    print()
    
    # Test Case 2: Expired ID
    print("2. Creating EXPIRED ID card (should fail validation)...")
    print("   Front side...")
    front2 = create_id_card_front(
        full_name="Ahmed Mohammad Ali",
        national_id="9876543210",
        date_of_birth="1985-03-20",
        filename="id_card_front_expired.png"
    )
    print("   Back side (Expiry: 2023-12-31)...")
    back2 = create_id_card_back(
        national_id="9876543210",
        issue_date="2013-12-31",
        expiry_date="2023-12-31",  # Expired
        nationality="Jordan",
        filename="id_card_back_expired.png"
    )
    print()
    
    # Test Case 3: Different Person
    print("3. Creating ID card for different person (Fatima Hassan Muhammad)...")
    print("   Front side...")
    front3 = create_id_card_front(
        full_name="Fatima Hassan Muhammad",
        national_id="5555555555",
        date_of_birth="1992-08-10",
        filename="id_card_front_fatima.png"
    )
    print("   Back side...")
    back3 = create_id_card_back(
        national_id="5555555555",
        issue_date="2019-06-15",
        expiry_date="2029-06-15",
        nationality="Jordan",
        filename="id_card_back_fatima.png"
    )
    print()
    
    # Test Case 4: Poor Quality Image (for testing OCR confidence)
    print("4. Creating POOR QUALITY ID card (low OCR confidence test)...")
    print("   Creating blurry front image...")
    front4 = create_id_card_front(
        full_name="Ahmed Mohammad Ali",
        national_id="1111111111",
        filename="id_card_front_blurry.png"
    )
    # Apply blur to simulate poor quality
    img = Image.open(front4)
    img_blurred = img.filter(ImageFilter.GaussianBlur(radius=3))
    img_blurred.save(front4)
    print(f"   ✅ Applied blur effect: {front4}")
    
    print("   Creating blurry back image...")
    back4 = create_id_card_back(
        national_id="1111111111",
        filename="id_card_back_blurry.png"
    )
    # Apply blur
    img = Image.open(back4)
    img_blurred = img.filter(ImageFilter.GaussianBlur(radius=3))
    img_blurred.save(back4)
    print(f"   ✅ Applied blur effect: {back4}")
    print()
    
    print("="*80)
    print("✅ ALL MOCK ID CARD IMAGES CREATED SUCCESSFULLY!")
    print("="*80)
    print(f"\n📁 Location: {TEST_ID_DIR}/\n")
    
    print("ID Card Pairs Created:\n")
    
    print("1. Ahmed Mohammad Ali (Main Test - VALID)")
    print("   - Front: id_card_front_ahmed_mohammad_ali.png")
    print("   - Back:  id_card_back_ahmed_mohammad_ali.png")
    print("   - National ID: 1234567890")
    print("   - Status: ✅ VALID (expires 2029-12-31)")
    print()
    
    print("2. Ahmed Mohammad Ali (Expired - SHOULD FAIL)")
    print("   - Front: id_card_front_expired.png")
    print("   - Back:  id_card_back_expired.png")
    print("   - National ID: 9876543210")
    print("   - Status: ❌ EXPIRED (expired 2023-12-31)")
    print()
    
    print("3. Fatima Hassan Muhammad (Different Person)")
    print("   - Front: id_card_front_fatima.png")
    print("   - Back:  id_card_back_fatima.png")
    print("   - National ID: 5555555555")
    print("   - Status: ✅ VALID (expires 2029-06-15)")
    print()
    
    print("4. Ahmed Mohammad Ali (Poor Quality - Low OCR)")
    print("   - Front: id_card_front_blurry.png (BLURRED)")
    print("   - Back:  id_card_back_blurry.png (BLURRED)")
    print("   - National ID: 1111111111")
    print("   - Status: ⚠️ LOW QUALITY (may fail OCR confidence check)")
    print()
    
    print("="*80)
    print("\n💡 How to use these ID card images:\n")
    print("For PASSING test (name + date match):")
    print("  - Use: id_card_front_ahmed_mohammad_ali.png + id_card_back_ahmed_mohammad_ali.png")
    print("  - With: salary_valid_*.pdf (current month)")
    print("  - Expected: ✅ APPROVED\n")
    
    print("For FAILING test (expired ID):")
    print("  - Use: id_card_front_expired.png + id_card_back_expired.png")
    print("  - With: Any salary PDF")
    print("  - Expected: ❌ REJECTED (Expired ID)\n")
    
    print("For name mismatch test:")
    print("  - Use: id_card_front_fatima.png + id_card_back_fatima.png")
    print("  - With: salary_valid_*.pdf (has different name)")
    print("  - Expected: ❌ REJECTED (Name mismatch)\n")
    
    print("For OCR quality test:")
    print("  - Use: id_card_front_blurry.png + id_card_back_blurry.png")
    print("  - Expected: ⚠️ May fail due to low OCR confidence (< 75%)\n")
    
    print("="*80)


if __name__ == "__main__":
    generate_test_id_cards()