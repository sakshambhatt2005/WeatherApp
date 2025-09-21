#!/usr/bin/env python3
"""
Convert Markdown to PDF using reportlab
"""

try:
    from reportlab.lib.pagesizes import letter, A4
    from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, PageBreak
    from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
    from reportlab.lib.units import inch
    from reportlab.lib import colors
    import re
    import os
except ImportError:
    print("Installing required packages...")
    import subprocess
    subprocess.check_call(["pip", "install", "reportlab"])
    from reportlab.lib.pagesizes import letter, A4
    from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, PageBreak
    from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
    from reportlab.lib.units import inch
    from reportlab.lib import colors
    import re
    import os

def markdown_to_pdf(markdown_file, output_file):
    # Read markdown file
    with open(markdown_file, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Create PDF document
    doc = SimpleDocTemplate(output_file, pagesize=A4, rightMargin=72, leftMargin=72, topMargin=72, bottomMargin=18)
    
    # Get styles
    styles = getSampleStyleSheet()
    
    # Create custom styles
    title_style = ParagraphStyle(
        'CustomTitle',
        parent=styles['Heading1'],
        fontSize=24,
        spaceAfter=30,
        textColor=colors.darkblue,
        alignment=1  # Center alignment
    )
    
    heading1_style = ParagraphStyle(
        'CustomHeading1',
        parent=styles['Heading1'],
        fontSize=18,
        spaceAfter=12,
        textColor=colors.darkblue
    )
    
    heading2_style = ParagraphStyle(
        'CustomHeading2',
        parent=styles['Heading2'],
        fontSize=16,
        spaceAfter=10,
        textColor=colors.darkgreen
    )
    
    heading3_style = ParagraphStyle(
        'CustomHeading3',
        parent=styles['Heading3'],
        fontSize=14,
        spaceAfter=8,
        textColor=colors.darkred
    )
    
    code_style = ParagraphStyle(
        'CodeStyle',
        parent=styles['Normal'],
        fontSize=10,
        fontName='Courier',
        leftIndent=20,
        rightIndent=20,
        spaceAfter=6,
        backgroundColor=colors.lightgrey
    )
    
    normal_style = ParagraphStyle(
        'NormalStyle',
        parent=styles['Normal'],
        fontSize=11,
        spaceAfter=6
    )
    
    # Parse markdown content
    elements = []
    lines = content.split('\n')
    
    i = 0
    while i < len(lines):
        line = lines[i].strip()
        
        if line.startswith('# '):
            # Main title
            title = line[2:].strip()
            elements.append(Paragraph(title, title_style))
            elements.append(Spacer(1, 12))
            
        elif line.startswith('## '):
            # Heading 1
            heading = line[3:].strip()
            elements.append(Paragraph(heading, heading1_style))
            elements.append(Spacer(1, 6))
            
        elif line.startswith('### '):
            # Heading 2
            heading = line[4:].strip()
            elements.append(Paragraph(heading, heading2_style))
            elements.append(Spacer(1, 4))
            
        elif line.startswith('#### '):
            # Heading 3
            heading = line[5:].strip()
            elements.append(Paragraph(heading, heading3_style))
            elements.append(Spacer(1, 3))
            
        elif line.startswith('```'):
            # Code block
            code_lines = []
            i += 1
            while i < len(lines) and not lines[i].strip().startswith('```'):
                code_lines.append(lines[i])
                i += 1
            
            code_text = '\n'.join(code_lines)
            elements.append(Paragraph(code_text, code_style))
            elements.append(Spacer(1, 6))
            
        elif line.startswith('- ') or line.startswith('* '):
            # Bullet point
            text = line[2:].strip()
            elements.append(Paragraph(f"• {text}", normal_style))
            
        elif line.startswith('**') and line.endswith('**'):
            # Bold text
            text = line[2:-2].strip()
            bold_style = ParagraphStyle('BoldStyle', parent=normal_style, fontName='Helvetica-Bold')
            elements.append(Paragraph(text, bold_style))
            
        elif line.startswith('`') and line.endswith('`'):
            # Inline code
            text = line[1:-1].strip()
            elements.append(Paragraph(f"<font name='Courier'>{text}</font>", normal_style))
            
        elif line.startswith('---'):
            # Horizontal rule
            elements.append(Spacer(1, 12))
            elements.append(Paragraph("_" * 50, normal_style))
            elements.append(Spacer(1, 12))
            
        elif line.strip():
            # Regular paragraph
            elements.append(Paragraph(line, normal_style))
            
        else:
            # Empty line
            elements.append(Spacer(1, 3))
        
        i += 1
    
    # Build PDF
    doc.build(elements)
    print(f"PDF created successfully: {output_file}")

if __name__ == "__main__":
    markdown_file = "WeatherApp_Development_Guide.md"
    output_file = "WeatherApp_Development_Guide.pdf"
    
    if os.path.exists(markdown_file):
        markdown_to_pdf(markdown_file, output_file)
    else:
        print(f"Error: {markdown_file} not found!")
