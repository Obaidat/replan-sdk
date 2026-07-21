"""
Mock Salary Statement PDF Generator
Creates realistic Jordanian salary statement PDFs for testing

Install: pip install reportlab
Run: python mock_salary_generator.py
Output: salary_statement_*.pdf files in ./mock_data/ directory
"""

from reportlab.lib.pagesizes import letter, A4
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import inch, cm
from reportlab.platypus import SimpleDocTemplate, Table, TableStyle, Paragraph, Spacer
from reportlab.lib import colors
from reportlab.pdfgen import canvas
from datetime import datetime, timedelta
import random

# Create mock data directory
import os
os.makedirs("./mock_data", exist_ok=True)


class MockSalaryStatementGenerator:
    """Generate realistic mock salary statement PDFs"""
    
    # Sample data
    JORDANIAN_NAMES = [
        "Ahmed Mohammad Ali",
        "Mohammad Hassan Ibrahim",
        "Fatima Abdul Aziz",
        "Omar Khalid Mahmoud",
        "Layla Samir Abdullah",
        "Noor Jamal Karim",
        "Hassan Amr Youssef",
        "Dina Walid Bashir",
        "Karim Rashed Nizar",
        "Hana Majid Saleh"
    ]
    
    COMPANIES = [
        "Tech Corp Jordan",
        "Arab Bank PLC",
        "Orange Jordan",
        "Zain Jordan",
        "Fastlink Ltd",
        "Jordan Telecom",
        "Global Finance Solutions",
        "Middle East Digital Services",
        "Jordan IT Consulting",
        "Elite Business Group"
    ]
    
    SALARY_RANGES = {
        "junior": (2000, 3500),
        "mid": (3500, 6000),
        "senior": (6000, 10000),
        "manager": (10000, 15000)
    }
    
    def __init__(self):
        self.styles = getSampleStyleSheet()
    
    def generate_salary_pdf(
        self,
        employee_name: str = None,
        salary_month: str = None,
        net_salary: float = None,
        company_name: str = None,
        filename: str = None,
        level: str = "mid"
    ) -> str:
        """
        Generate a mock salary statement PDF
        
        Args:
            employee_name: Name of employee (random if None)
            salary_month: Month in YYYY-MM format (current month if None)
            net_salary: Net salary amount (random if None)
            company_name: Company name (random if None)
            filename: Output filename (auto-generated if None)
            level: Salary level - junior, mid, senior, manager
            
        Returns:
            Path to generated PDF
        """
        
        # Generate random data if not provided
        if not employee_name:
            employee_name = random.choice(self.JORDANIAN_NAMES)
        
        if not salary_month:
            salary_month = datetime.now().strftime("%Y-%m")
        
        if not net_salary:
            min_sal, max_sal = self.SALARY_RANGES.get(level, (3000, 6000))
            net_salary = random.randint(min_sal, max_sal)
        
        if not company_name:
            company_name = random.choice(self.COMPANIES)
        
        if not filename:
            timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
            filename = f"./mock_data/salary_statement_{employee_name.replace(' ', '_')}_{timestamp}.pdf"
        else:
            filename = f"./mock_data/{filename}"
        
        # Create PDF
        doc = SimpleDocTemplate(filename, pagesize=A4)
        elements = []
        
        # Add header
        header_style = ParagraphStyle(
            'CustomHeader',
            parent=self.styles['Heading1'],
            fontSize=18,
            textColor=colors.HexColor('#1a5490'),
            spaceAfter=6,
            alignment=1  # Center
        )
        
        elements.append(Paragraph("SALARY STATEMENT", header_style))
        elements.append(Spacer(1, 0.2*inch))
        
        # Company info section
        company_style = ParagraphStyle(
            'CompanyInfo',
            parent=self.styles['Normal'],
            fontSize=11,
            spaceAfter=6
        )
        
        elements.append(Paragraph(f"<b>Company Name:</b> {company_name}", company_style))
        elements.append(Paragraph(f"<b>Salary Period:</b> {salary_month}", company_style))
        elements.append(Spacer(1, 0.2*inch))
        
        # Employee info section
        elements.append(Paragraph("<b>Employee Information</b>", self.styles['Heading2']))
        
        employee_data = [
            ["Employee Name:", employee_name],
            ["Employee ID:", f"EMP-{random.randint(10000, 99999)}"],
            ["Designation:", random.choice(["Software Engineer", "Project Manager", "Business Analyst", "Senior Consultant", "HR Specialist"])],
            ["Department:", random.choice(["Engineering", "Operations", "Finance", "HR", "Sales"])],
        ]
        
        employee_table = Table(employee_data, colWidths=[2*inch, 3*inch])
        employee_table.setStyle(TableStyle([
            ('BACKGROUND', (0, 0), (0, -1), colors.HexColor('#e8f0f7')),
            ('TEXTCOLOR', (0, 0), (-1, -1), colors.black),
            ('ALIGN', (0, 0), (-1, -1), 'LEFT'),
            ('FONTNAME', (0, 0), (0, -1), 'Helvetica-Bold'),
            ('FONTSIZE', (0, 0), (-1, -1), 10),
            ('BOTTOMPADDING', (0, 0), (-1, -1), 8),
            ('GRID', (0, 0), (-1, -1), 1, colors.grey)
        ]))
        
        elements.append(employee_table)
        elements.append(Spacer(1, 0.3*inch))
        
        # Salary details section
        elements.append(Paragraph("<b>Salary Details</b>", self.styles['Heading2']))
        
        gross_salary = net_salary * 1.15  # Add 15% for taxes/deductions
        tax_deduction = gross_salary - net_salary
        
        salary_data = [
            ["Description", "Amount (JOD)"],
            ["Basic Salary", f"{net_salary * 0.8:.2f}"],
            ["Allowances", f"{gross_salary * 0.15:.2f}"],
            ["Gross Salary", f"{gross_salary:.2f}"],
            ["Tax & Deductions", f"{tax_deduction:.2f}"],
            ["Net Salary", f"{net_salary:.2f}"],
        ]
        
        salary_table = Table(salary_data, colWidths=[3*inch, 2*inch])
        salary_table.setStyle(TableStyle([
            ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#1a5490')),
            ('TEXTCOLOR', (0, 0), (-1, 0), colors.whitesmoke),
            ('ALIGN', (0, 0), (-1, -1), 'CENTER'),
            ('FONTNAME', (0, 0), (-1, 0), 'Helvetica-Bold'),
            ('FONTNAME', (0, -1), (-1, -1), 'Helvetica-Bold'),
            ('FONTSIZE', (0, 0), (-1, -1), 10),
            ('BOTTOMPADDING', (0, 0), (-1, -1), 10),
            ('GRID', (0, 0), (-1, -1), 1, colors.grey),
            ('BACKGROUND', (0, -1), (-1, -1), colors.HexColor('#e8f0f7')),
            ('TOPPADDING', (0, -1), (-1, -1), 12),
        ]))
        
        elements.append(salary_table)
        elements.append(Spacer(1, 0.3*inch))
        
        # Bank transfer info
        elements.append(Paragraph("<b>Bank Transfer Information</b>", self.styles['Heading2']))
        
        bank_data = [
            ["Bank Name:", "Arab Bank PLC"],
            ["Account Number:", f"**{random.randint(1000, 9999)}"],
            ["Payment Date:", f"2024-{salary_month.split('-')[1]}-30"],
        ]
        
        bank_table = Table(bank_data, colWidths=[2*inch, 3*inch])
        bank_table.setStyle(TableStyle([
            ('BACKGROUND', (0, 0), (0, -1), colors.HexColor('#e8f0f7')),
            ('TEXTCOLOR', (0, 0), (-1, -1), colors.black),
            ('ALIGN', (0, 0), (-1, -1), 'LEFT'),
            ('FONTNAME', (0, 0), (0, -1), 'Helvetica-Bold'),
            ('FONTSIZE', (0, 0), (-1, -1), 10),
            ('BOTTOMPADDING', (0, 0), (-1, -1), 8),
            ('GRID', (0, 0), (-1, -1), 1, colors.grey)
        ]))
        
        elements.append(bank_table)
        elements.append(Spacer(1, 0.4*inch))
        
        # Footer
        footer_style = ParagraphStyle(
            'Footer',
            parent=self.styles['Normal'],
            fontSize=8,
            textColor=colors.grey,
            alignment=1
        )
        
        elements.append(Paragraph(
            "This is an automated generated salary statement. For inquiries, please contact HR Department.",
            footer_style
        ))
        elements.append(Paragraph(
            f"Generated: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}",
            footer_style
        ))
        
        # Build PDF
        doc.build(elements)
        
        print(f"✅ Generated: {filename}")
        print(f"   Employee: {employee_name}")
        print(f"   Month: {salary_month}")
        print(f"   Net Salary: {net_salary} JOD")
        print(f"   Company: {company_name}")
        print()
        
        return filename


def create_test_salary_statements():
    """Create multiple test salary statement PDFs"""
    
    generator = MockSalaryStatementGenerator()
    
    print("=" * 80)
    print("GENERATING MOCK SALARY STATEMENT PDFs FOR TESTING")
    print("=" * 80)
    print()
    
    # Test Case 1: Current month, exact name match
    print("Test Case 1: Current Month (Should PASS)")
    print("-" * 80)
    generator.generate_salary_pdf(
        employee_name="Ahmed Mohammad Ali",
        salary_month=datetime.now().strftime("%Y-%m"),
        net_salary=4500,
        company_name="Tech Corp Jordan",
        filename="test_case_1_pass.pdf",
        level="mid"
    )
    
    # Test Case 2: Current month, slight name variation
    print("Test Case 2: Current Month with Similar Name (Should PASS with 90% fuzzy match)")
    print("-" * 80)
    generator.generate_salary_pdf(
        employee_name="Ahmed Mohammad",  # Missing "Ali" - will test fuzzy matching
        salary_month=datetime.now().strftime("%Y-%m"),
        net_salary=5200,
        company_name="Arab Bank PLC",
        filename="test_case_2_fuzzy_pass.pdf",
        level="mid"
    )
    
    # Test Case 3: Previous month (Should FAIL)
    print("Test Case 3: Previous Month (Should FAIL - Outdated Document)")
    print("-" * 80)
    last_month = (datetime.now() - timedelta(days=30)).strftime("%Y-%m")
    generator.generate_salary_pdf(
        employee_name="Mohammad Hassan Ibrahim",
        salary_month=last_month,
        net_salary=3800,
        company_name="Orange Jordan",
        filename="test_case_3_old_month.pdf",
        level="junior"
    )
    
    # Test Case 4: Different name (Should FAIL - Name Mismatch)
    print("Test Case 4: Different Name (Should FAIL - Name Mismatch)")
    print("-" * 80)
    generator.generate_salary_pdf(
        employee_name="Fatima Abdul Aziz",  # Different name
        salary_month=datetime.now().strftime("%Y-%m"),
        net_salary=4200,
        company_name="Fastlink Ltd",
        filename="test_case_4_name_mismatch.pdf",
        level="mid"
    )
    
    # Test Case 5: High salary (Senior level)
    print("Test Case 5: Senior Level Salary (Should PASS)")
    print("-" * 80)
    generator.generate_salary_pdf(
        employee_name="Omar Khalid Mahmoud",
        salary_month=datetime.now().strftime("%Y-%m"),
        net_salary=8500,
        company_name="Global Finance Solutions",
        filename="test_case_5_senior.pdf",
        level="senior"
    )
    
    # Test Case 6: Custom realistic data
    print("Test Case 6: Custom Data (Realistic Entry Level)")
    print("-" * 80)
    generator.generate_salary_pdf(
        employee_name="Noor Jamal Karim",
        salary_month=datetime.now().strftime("%Y-%m"),
        net_salary=2800,
        company_name="Jordan IT Consulting",
        filename="test_case_6_junior.pdf",
        level="junior"
    )
    
    # Test Case 7: Manager level salary
    print("Test Case 7: Manager Level (Should PASS)")
    print("-" * 80)
    generator.generate_salary_pdf(
        employee_name="Karim Rashed Nizar",
        salary_month=datetime.now().strftime("%Y-%m"),
        net_salary=12500,
        company_name="Elite Business Group",
        filename="test_case_7_manager.pdf",
        level="manager"
    )
    
    print("=" * 80)
    print("✅ ALL MOCK SALARY STATEMENTS GENERATED!")
    print("=" * 80)
    print()
    print("Generated files in ./mock_data/ directory:")
    print()
    print("PASS Tests (Should work with extraction):")
    print("  ✅ test_case_1_pass.pdf                 - Exact name match, current month")
    print("  ✅ test_case_2_fuzzy_pass.pdf           - Fuzzy name match (90%), current month")
    print("  ✅ test_case_5_senior.pdf               - Senior salary, current month")
    print("  ✅ test_case_6_junior.pdf               - Junior salary, current month")
    print("  ✅ test_case_7_manager.pdf              - Manager salary, current month")
    print()
    print("FAIL Tests (Should trigger validation errors):")
    print("  ❌ test_case_3_old_month.pdf            - Previous month (too old)")
    print("  ❌ test_case_4_name_mismatch.pdf        - Different employee name")
    print()
    print("Now use these PDFs with COMPLETE_EXTRACTION_SYSTEM.py to test!")
    print("You'll also need mock ID card images (id_card_front.jpg & id_card_back.jpg)")
    print()


def create_single_salary_statement(
    name: str,
    month: str,
    salary: float,
    company: str,
    filename: str
):
    """Create a single custom salary statement PDF"""
    
    generator = MockSalaryStatementGenerator()
    
    print(f"\nGenerating custom salary statement...")
    generator.generate_salary_pdf(
        employee_name=name,
        salary_month=month,
        net_salary=salary,
        company_name=company,
        filename=filename
    )
    
    print(f"✅ Created: ./mock_data/{filename}")


if __name__ == "__main__":
    # Generate all test cases
    create_test_salary_statements()
    
    # Or create a single custom statement:
    # create_single_salary_statement(
    #     name="Ahmed Mohammad Ali",
    #     month="2024-07",
    #     salary=4500,
    #     company="Tech Corp Jordan",
    #     filename="custom_salary.pdf"
    # )