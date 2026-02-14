//////
//////package com.project.marketplace.service;
//////
//////import com.lowagie.text.*;
//////import com.lowagie.text.pdf.PdfPCell;
//////import com.lowagie.text.pdf.PdfPTable;
//////import com.lowagie.text.pdf.PdfWriter;
//////import com.project.marketplace.entity.Application;
//////import org.springframework.stereotype.Service;
//////
//////import java.awt.Color;
//////import java.io.ByteArrayInputStream;
//////import java.io.ByteArrayOutputStream;
//////import java.net.URL;
//////import java.text.SimpleDateFormat;
//////import java.util.Date;
//////
//////// REMOVED INCORRECT IMPORT: import javax.swing.text.Document; 
//////// Now it will correctly use com.lowagie.text.Document
//////
//////@Service
//////public class CertificateService {
//////
//////    // --- TYPE 1: ENROLLMENT / OFFER LETTER ---
//////    public ByteArrayInputStream generateEnrollmentCertificate(Application app) {
//////        return createPdf("OFFER LETTER / ENROLLMENT", 
//////            "This is to certify that",
//////            app.getDeveloper().getFullName(),
//////            "has been selected for the project:",
//////            app.getProject().getTitle(),
//////            "by Organization: " + app.getProject().getOrganization().getCompanyName(),
//////            "Date of Enrollment: " + formatDate(app.getAppliedAt()),
//////            app.getId());
//////    }
//////
//////    // --- TYPE 2: FINAL COMPLETION CERTIFICATE ---
//////    public ByteArrayInputStream generateCompletionCertificate(Application app) {
//////        return createPdf("CERTIFICATE OF COMPLETION", 
//////            "This certificate is proudly presented to",
//////            app.getDeveloper().getFullName(),
//////            "for successfully completing the project:",
//////            app.getProject().getTitle(),
//////            "Verified by ProjectHub & " + app.getProject().getOrganization().getCompanyName(),
//////            "Completed on: " + formatDate(app.getCompletedAt()),
//////            app.getId());
//////    }
//////
//////    // --- HELPER: COMMON PDF BUILDER ---
//////    private ByteArrayInputStream createPdf(String header, String subHeader, String name, String msg, String project, String footer, String date, Long appId) {
//////        // Now this refers to com.lowagie.text.Document correctly
//////        Document document = new Document(PageSize.A4.rotate());
//////        ByteArrayOutputStream out = new ByteArrayOutputStream();
//////
//////        try {
//////            PdfWriter.getInstance(document, out);
//////            document.open();
//////
//////            // --- 1. HEADER SECTION (Logo & StackHive) ---
//////            PdfPTable headerTable = new PdfPTable(2);
//////            headerTable.setWidthPercentage(100);
//////            headerTable.setWidths(new float[]{1f, 4f}); 
//////
//////            // Logo Cell
//////            PdfPCell logoCell = new PdfPCell();
//////            logoCell.setBorder(Rectangle.NO_BORDER);
//////            try {
//////                URL logoUrl = getClass().getResource("/logo.png");
//////                if (logoUrl != null) {
//////                    Image logo = Image.getInstance(logoUrl);
//////                    logo.scaleToFit(80, 80);
//////                    logoCell.addElement(logo);
//////                }
//////            } catch (Exception e) {
//////                // Ignore if logo missing
//////            }
//////            headerTable.addCell(logoCell);
//////
//////            // StackHive Text Cell
//////            Font brandFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.DARK_GRAY);
//////            PdfPCell brandCell = new PdfPCell(new Phrase("StackHive", brandFont));
//////            brandCell.setBorder(Rectangle.NO_BORDER);
//////            brandCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
//////            brandCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
//////            brandCell.setPaddingTop(10);
//////            headerTable.addCell(brandCell);
//////
//////            document.add(headerTable);
//////            document.add(new Paragraph("\n"));
//////            // ----------------------------------------------
//////
//////            // Styling
//////            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 28, Color.BLUE);
//////            Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, Color.BLACK);
//////            Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 16, Color.DARK_GRAY);
//////
//////            // Content
//////            Paragraph pHeader = new Paragraph(header, titleFont);
//////            pHeader.setAlignment(Element.ALIGN_CENTER);
//////            document.add(pHeader);
//////            
//////            document.add(new Paragraph("\n"));
//////
//////            Paragraph pSub = new Paragraph(subHeader, textFont);
//////            pSub.setAlignment(Element.ALIGN_CENTER);
//////            document.add(pSub);
//////
//////            document.add(new Paragraph("\n"));
//////
//////            Paragraph pName = new Paragraph(name, nameFont);
//////            pName.setAlignment(Element.ALIGN_CENTER);
//////            document.add(pName);
//////
//////            document.add(new Paragraph("\n"));
//////
//////            Paragraph pMsg = new Paragraph(msg, textFont);
//////            pMsg.setAlignment(Element.ALIGN_CENTER);
//////            document.add(pMsg);
//////
//////            Paragraph pProj = new Paragraph(project, nameFont);
//////            pProj.setAlignment(Element.ALIGN_CENTER);
//////            document.add(pProj);
//////
//////            document.add(new Paragraph("\n\n"));
//////
//////            // --- 2. FOOTER TABLE (Date, Sign, QR Link) ---
//////            PdfPTable footerTable = new PdfPTable(3);
//////            footerTable.setWidthPercentage(100);
//////            footerTable.setWidths(new float[]{1f, 1f, 1f});
//////
//////            // Date Cell
//////            PdfPCell c1 = new PdfPCell(new Phrase(date, textFont));
//////            c1.setBorder(Rectangle.NO_BORDER);
//////            c1.setHorizontalAlignment(Element.ALIGN_LEFT);
//////            c1.setVerticalAlignment(Element.ALIGN_BOTTOM);
//////            footerTable.addCell(c1);
//////
//////            // Verification Link Cell (Replaced QR code to avoid dependency errors)
//////            PdfPCell verifyCell = new PdfPCell();
//////            verifyCell.setBorder(Rectangle.NO_BORDER);
//////            verifyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
//////            
//////            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
//////            String verifyUrl = "ID: " + appId; 
//////            Paragraph verifyText = new Paragraph("Certificate Verification\n" + verifyUrl, smallFont);
//////            verifyText.setAlignment(Element.ALIGN_CENTER);
//////            verifyCell.addElement(verifyText);
//////            
//////            footerTable.addCell(verifyCell);
//////
//////            // Signature/Org Cell
//////            PdfPCell c2 = new PdfPCell(new Phrase(footer, textFont));
//////            c2.setBorder(Rectangle.NO_BORDER);
//////            c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
//////            c2.setVerticalAlignment(Element.ALIGN_BOTTOM);
//////            footerTable.addCell(c2);
//////
//////            document.add(footerTable);
//////            // --------------------------------------------
//////
//////            document.close();
//////
//////        } catch (DocumentException ex) {
//////            ex.printStackTrace();
//////        }
//////        return new ByteArrayInputStream(out.toByteArray());
//////    }
//////
//////    private String formatDate(java.time.Instant instant) {
//////        if (instant == null) return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
//////        return instant.toString().substring(0, 10);
//////    }
//////}
////
////package com.project.marketplace.service;
////
////import com.lowagie.text.*;
////import com.lowagie.text.pdf.*;
////import com.project.marketplace.entity.Application;
////import org.springframework.stereotype.Service;
////
////import java.awt.Color;
////import java.io.ByteArrayInputStream;
////import java.io.ByteArrayOutputStream;
////import java.text.SimpleDateFormat;
////import java.util.Date;
////
////@Service
////public class CertificateService {
////
////    // --- TYPE 1: ENROLLMENT LETTER ---
////    public ByteArrayInputStream generateEnrollmentCertificate(Application app) {
////        return buildProfessionalCertificate(
////            "CERTIFICATE OF ENROLLMENT",
////            app.getDeveloper().getFullName(),
////            getCollegeName(app),
////            "has been officially selected for the project",
////            app.getProject().getTitle(),
////            "Hosted by: " + app.getProject().getOrganization().getCompanyName(),
////            app.getAppliedAt(),
////            app.getId()
////        );
////    }
////
////    // --- TYPE 2: COMPLETION CERTIFICATE ---
////    public ByteArrayInputStream generateCompletionCertificate(Application app) {
////        return buildProfessionalCertificate(
////            "CERTIFICATE OF COMPLETION",
////            app.getDeveloper().getFullName(),
////            getCollegeName(app),
////            "has successfully completed the 4-week project based learning on",
////            app.getProject().getTitle(),
////            "Conducted by: " + app.getProject().getOrganization().getCompanyName(),
////            app.getCompletedAt(),
////            app.getId()
////        );
////    }
////
////    // Helper to get College Name safely
////    private String getCollegeName(Application app) {
////        String college = app.getDeveloper().getAcademicCollege();
////        return (college != null && !college.isEmpty()) ? college : "ProjectHub Developer Community";
////    }
////
////    // --- MAIN PDF BUILDER (Based on your design) ---
////    private ByteArrayInputStream buildProfessionalCertificate(String title, String name, String college, String bodyText, String projectTitle, String footerOrg, java.time.Instant dateInstant, Long certId) {
////        Document document = new Document(PageSize.A4.rotate());
////        ByteArrayOutputStream out = new ByteArrayOutputStream();
////
////        try {
////            PdfWriter writer = PdfWriter.getInstance(document, out);
////            document.open();
////
////            // --- 1. BORDER DESIGN ---
////            PdfContentByte canvas = writer.getDirectContent();
////            Rectangle pageSize = document.getPageSize();
////            canvas.setLineWidth(3f);
////            canvas.setColorStroke(new Color(23, 37, 84)); // Dark Blue Border
////            // Main Border
////            canvas.rectangle(20, 20, pageSize.getWidth() - 40, pageSize.getHeight() - 40);
////            canvas.stroke();
////            
////            // Inner Thin Border
////            canvas.setLineWidth(1f);
////            canvas.setColorStroke(Color.GRAY);
////            canvas.rectangle(25, 25, pageSize.getWidth() - 50, pageSize.getHeight() - 50);
////            canvas.stroke();
////
////            // --- FONTS ---
////            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, new Color(23, 37, 84)); // Dark Blue
////            Font refFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
////            Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 32, new Color(185, 28, 28)); // Red/Orange for Name
////            Font collegeFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLACK);
////            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 14, Color.GRAY);
////            Font projectFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.BLACK);
////            
////            // --- 2. TOP HEADER (Brand + Ref No) ---
////            PdfPTable topTable = new PdfPTable(2);
////            topTable.setWidthPercentage(90);
////            topTable.setSpacingBefore(20);
////            topTable.setWidths(new float[]{3f, 1f});
////
////            // Left: Brand Name
////            PdfPCell brandCell = new PdfPCell(new Phrase("ProjectHub", headerFont));
////            brandCell.setBorder(Rectangle.NO_BORDER);
////            brandCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
////            topTable.addCell(brandCell);
////
////            // Right: Ref No & Date
////            String dateStr = formatDate(dateInstant);
////            String refNo = "C.No: PH-" + String.format("%06d", certId);
////            
////            Paragraph refPara = new Paragraph(refNo + "\nDate: " + dateStr, refFont);
////            refPara.setAlignment(Element.ALIGN_RIGHT);
////            
////            PdfPCell refCell = new PdfPCell(refPara);
////            refCell.setBorder(Rectangle.NO_BORDER);
////            refCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
////            topTable.addCell(refCell);
////
////            document.add(topTable);
////
////            // --- 3. TITLE ---
////            Paragraph pTitle = new Paragraph(title, headerFont);
////            pTitle.setAlignment(Element.ALIGN_CENTER);
////            pTitle.setSpacingBefore(30);
////            pTitle.setSpacingAfter(10);
////            document.add(pTitle);
////
////            // Line Separator
////            // document.add(new Paragraph("_________________________________________________", bodyFont));
////
////            // --- 4. CANDIDATE NAME ---
////            Paragraph pName = new Paragraph(name.toUpperCase(), nameFont);
////            pName.setAlignment(Element.ALIGN_CENTER);
////            pName.setSpacingBefore(20);
////            document.add(pName);
////
////            // --- 5. COLLEGE NAME ---
////            Paragraph pCollege = new Paragraph(college, collegeFont);
////            pCollege.setAlignment(Element.ALIGN_CENTER);
////            pCollege.setSpacingBefore(5);
////            document.add(pCollege);
////
////            // --- 6. BODY TEXT ---
////            Paragraph pBody = new Paragraph("\n" + bodyText, bodyFont);
////            pBody.setAlignment(Element.ALIGN_CENTER);
////            document.add(pBody);
////
////            // --- 7. PROJECT TITLE ---
////            Paragraph pProj = new Paragraph(projectTitle, projectFont);
////            pProj.setAlignment(Element.ALIGN_CENTER);
////            pProj.setSpacingBefore(10);
////            document.add(pProj);
////            
////            Paragraph pConducted = new Paragraph(footerOrg + "\n\n", bodyFont);
////            pConducted.setAlignment(Element.ALIGN_CENTER);
////            document.add(pConducted);
////
////            // --- 8. FOOTER (Signatures) ---
////            PdfPTable footerTable = new PdfPTable(3);
////            footerTable.setWidthPercentage(90);
////            footerTable.setSpacingBefore(50);
////            footerTable.setWidths(new float[]{1f, 1f, 1f});
////
////            // Sign 1
////            PdfPCell s1 = new PdfPCell(new Phrase("ProjectHub Admin\n(Authorized Signatory)", refFont));
////            s1.setBorder(Rectangle.TOP);
////            s1.setHorizontalAlignment(Element.ALIGN_CENTER);
////            s1.setPaddingTop(10);
////            footerTable.addCell(s1);
////
////            // Verification Link (Center)
////            PdfPCell s2 = new PdfPCell(new Phrase("Verify at:\nprojecthub.com/verify/" + certId, refFont));
////            s2.setBorder(Rectangle.NO_BORDER);
////            s2.setHorizontalAlignment(Element.ALIGN_CENTER);
////            footerTable.addCell(s2);
////
////            // Sign 2
////            PdfPCell s3 = new PdfPCell(new Phrase("Organization Head\n(Project Mentor)", refFont));
////            s3.setBorder(Rectangle.TOP);
////            s3.setHorizontalAlignment(Element.ALIGN_CENTER);
////            s3.setPaddingTop(10);
////            footerTable.addCell(s3);
////
////            document.add(footerTable);
////
////            document.close();
////
////        } catch (DocumentException ex) {
////            ex.printStackTrace();
////        }
////        return new ByteArrayInputStream(out.toByteArray());
////    }
////
////    private String formatDate(java.time.Instant instant) {
////        if (instant == null) return new SimpleDateFormat("dd MMM yyyy").format(new Date());
////        Date date = Date.from(instant);
////        return new SimpleDateFormat("dd MMM yyyy").format(date);
////    }
////}
//
//
//
//package com.project.marketplace.service;
//
//import com.lowagie.text.*;
//import com.lowagie.text.pdf.PdfContentByte;
//import com.lowagie.text.pdf.PdfPCell;
//import com.lowagie.text.pdf.PdfPTable;
//import com.lowagie.text.pdf.PdfWriter;
//import com.project.marketplace.entity.Application;
//import org.springframework.stereotype.Service;
//
//import java.awt.Color;
//import java.io.ByteArrayInputStream;
//import java.io.ByteArrayOutputStream;
//import java.net.URL;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//
//// ZXing Imports for QR Code
//import com.google.zxing.BarcodeFormat;
//import com.google.zxing.client.j2se.MatrixToImageWriter;
//import com.google.zxing.common.BitMatrix;
//import com.google.zxing.qrcode.QRCodeWriter;
//
//@Service
//public class CertificateService {
//
//    // --- TYPE 1: ENROLLMENT LETTER ---
//    public ByteArrayInputStream generateEnrollmentCertificate(Application app) {
//        return buildProfessionalCertificate(
//            "CERTIFICATE OF ENROLLMENT",
//            app.getDeveloper().getFullName(),
//            getCollegeName(app),
//            "has been officially selected for the project",
//            app.getProject().getTitle(),
//            "Hosted by: " + app.getProject().getOrganization().getCompanyName(),
//            app.getAppliedAt(),
//            app.getId()
//        );
//    }
//
//    // --- TYPE 2: COMPLETION CERTIFICATE ---
//    public ByteArrayInputStream generateCompletionCertificate(Application app) {
//        return buildProfessionalCertificate(
//            "CERTIFICATE OF COMPLETION",
//            app.getDeveloper().getFullName(),
//            getCollegeName(app),
//            "has successfully completed the 4-week project based learning on",
//            app.getProject().getTitle(),
//            "Conducted by: " + app.getProject().getOrganization().getCompanyName(),
//            app.getCompletedAt(),
//            app.getId()
//        );
//    }
//
//    // Helper to get College Name safely
//    private String getCollegeName(Application app) {
//        String college = app.getDeveloper().getAcademicCollege();
//        return (college != null && !college.isEmpty()) ? college : "ProjectHub Developer Community";
//    }
//
//    // --- MAIN PDF BUILDER ---
//    private ByteArrayInputStream buildProfessionalCertificate(String title, String name, String college, String bodyText, String projectTitle, String footerOrg, java.time.Instant dateInstant, Long certId) {
//        Document document = new Document(PageSize.A4.rotate());
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//
//        try {
//            PdfWriter writer = PdfWriter.getInstance(document, out);
//            document.open();
//
//            // --- 1. BORDER DESIGN ---
//            PdfContentByte canvas = writer.getDirectContent();
//            Rectangle pageSize = document.getPageSize();
//            canvas.setLineWidth(3f);
//            canvas.setColorStroke(new Color(23, 37, 84)); // Dark Blue Border
//            // Main Border
//            canvas.rectangle(20, 20, pageSize.getWidth() - 40, pageSize.getHeight() - 40);
//            canvas.stroke();
//            
//            // Inner Thin Border
//            canvas.setLineWidth(1f);
//            canvas.setColorStroke(Color.GRAY);
//            canvas.rectangle(25, 25, pageSize.getWidth() - 50, pageSize.getHeight() - 50);
//            canvas.stroke();
//
//            // --- FONTS ---
//            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, new Color(23, 37, 84)); 
//            Font refFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
//            Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 32, new Color(185, 28, 28)); 
//            Font collegeFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLACK);
//            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 14, Color.GRAY);
//            Font projectFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.BLACK);
//            
//            // --- 2. TOP HEADER (Brand + Ref No) ---
//            PdfPTable topTable = new PdfPTable(2);
//            topTable.setWidthPercentage(90);
//            topTable.setSpacingBefore(10); // Reduced spacing
//            topTable.setWidths(new float[]{3f, 1f});
//
//            // Left: Brand Name
//            PdfPCell brandCell = new PdfPCell(new Phrase("ProjectHub", headerFont));
//            brandCell.setBorder(Rectangle.NO_BORDER);
//            brandCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
//            topTable.addCell(brandCell);
//
//            // Right: Ref No & Date
//            String dateStr = formatDate(dateInstant);
//            String refNo = "C.No: PH-" + String.format("%06d", certId);
//            
//            Paragraph refPara = new Paragraph(refNo + "\nDate: " + dateStr, refFont);
//            refPara.setAlignment(Element.ALIGN_RIGHT);
//            
//            PdfPCell refCell = new PdfPCell(refPara);
//            refCell.setBorder(Rectangle.NO_BORDER);
//            refCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
//            topTable.addCell(refCell);
//
//            document.add(topTable);
//
//            // --- 3. BODY CONTENT ---
//            // Reduced spacing to fit on one page
//            Paragraph pTitle = new Paragraph(title, headerFont);
//            pTitle.setAlignment(Element.ALIGN_CENTER);
//            pTitle.setSpacingBefore(20); 
//            pTitle.setSpacingAfter(5);
//            document.add(pTitle);
//
//            Paragraph pName = new Paragraph(name.toUpperCase(), nameFont);
//            pName.setAlignment(Element.ALIGN_CENTER);
//            pName.setSpacingBefore(10);
//            document.add(pName);
//
//            Paragraph pCollege = new Paragraph(college, collegeFont);
//            pCollege.setAlignment(Element.ALIGN_CENTER);
//            pCollege.setSpacingBefore(5);
//            document.add(pCollege);
//
//            Paragraph pBody = new Paragraph("\n" + bodyText, bodyFont);
//            pBody.setAlignment(Element.ALIGN_CENTER);
//            document.add(pBody);
//
//            Paragraph pProj = new Paragraph(projectTitle, projectFont);
//            pProj.setAlignment(Element.ALIGN_CENTER);
//            pProj.setSpacingBefore(5);
//            document.add(pProj);
//            
//            Paragraph pConducted = new Paragraph(footerOrg, bodyFont); // Removed extra newlines
//            pConducted.setAlignment(Element.ALIGN_CENTER);
//            document.add(pConducted);
//
//            // --- 4. FOOTER (Signatures & QR Code) ---
//            PdfPTable footerTable = new PdfPTable(3);
//            footerTable.setWidthPercentage(90);
//            footerTable.setSpacingBefore(20); // Reduced spacing
//            footerTable.setWidths(new float[]{1f, 1f, 1f});
//
//            // Sign 1
//            PdfPCell s1 = new PdfPCell(new Phrase("ProjectHub Admin\n(Authorized Signatory)", refFont));
//            s1.setBorder(Rectangle.TOP);
//            s1.setHorizontalAlignment(Element.ALIGN_CENTER);
//            s1.setPaddingTop(10);
//            s1.setVerticalAlignment(Element.ALIGN_BOTTOM);
//            footerTable.addCell(s1);
//
//            // QR Code Cell (Center)
//            PdfPCell qrCell = new PdfPCell();
//            qrCell.setBorder(Rectangle.NO_BORDER);
//            qrCell.setHorizontalAlignment(Element.ALIGN_CENTER);
//            qrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
//            
//            try {
//                // Generate Real QR Code
//                // Use localhost for testing, uncomment production link later
//                String verifyUrl = "http://localhost:8080/api/public/verify/certificate/" + certId;
//                // String verifyUrl = "https://projecthub-backend-production.up.railway.app/api/public/verify/certificate/" + certId;
//                
//                byte[] qrBytes = generateQRCodeImage(verifyUrl, 100, 100);
//                Image qrImage = Image.getInstance(qrBytes);
//                qrCell.addElement(qrImage);
//                
//                Paragraph scanText = new Paragraph("Scan to Verify", FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY));
//                scanText.setAlignment(Element.ALIGN_CENTER);
//                qrCell.addElement(scanText);
//            } catch (Exception e) {
//                System.err.println("QR Generation Failed: " + e.getMessage());
//                qrCell.addElement(new Phrase("Verification ID: " + certId));
//            }
//            footerTable.addCell(qrCell);
//
//            // Sign 2
//            PdfPCell s3 = new PdfPCell(new Phrase("Organization Head\n(Project Mentor)", refFont));
//            s3.setBorder(Rectangle.TOP);
//            s3.setHorizontalAlignment(Element.ALIGN_CENTER);
//            s3.setPaddingTop(10);
//            s3.setVerticalAlignment(Element.ALIGN_BOTTOM);
//            footerTable.addCell(s3);
//
//            document.add(footerTable);
//
//            document.close();
//
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//        return new ByteArrayInputStream(out.toByteArray());
//    }
//
//    // --- HELPER: GENERATE QR CODE IMAGE ---
//    private byte[] generateQRCodeImage(String text, int width, int height) throws Exception {
//        QRCodeWriter qrCodeWriter = new QRCodeWriter();
//        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
//
//        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
//        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
//        return pngOutputStream.toByteArray();
//    }
//
//    private String formatDate(java.time.Instant instant) {
//        if (instant == null) return new SimpleDateFormat("dd MMM yyyy").format(new Date());
//        Date date = Date.from(instant);
//        return new SimpleDateFormat("dd MMM yyyy").format(date);
//    }
//}



package com.project.marketplace.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.project.marketplace.entity.Application;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;

// ZXing Imports for QR Code
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

@Service
public class CertificateService {

    // --- TYPE 1: ENROLLMENT LETTER ---
    public ByteArrayInputStream generateEnrollmentCertificate(Application app) {
        return buildProfessionalCertificate(
            "CERTIFICATE OF ENROLLMENT",
            app.getDeveloper().getFullName(),
            getCollegeName(app),
            "has been officially selected for the project",
            app.getProject().getTitle(),
            "Hosted by: " + app.getProject().getOrganization().getCompanyName(),
            app.getAppliedAt(),
            app.getId()
        );
    }

    // --- TYPE 2: COMPLETION CERTIFICATE ---
    public ByteArrayInputStream generateCompletionCertificate(Application app) {
        return buildProfessionalCertificate(
            "CERTIFICATE OF COMPLETION",
            app.getDeveloper().getFullName(),
            getCollegeName(app),
            "has successfully completed the project based learning on",
            app.getProject().getTitle(),
            "Conducted by: " + app.getProject().getOrganization().getCompanyName(),
            app.getCompletedAt(),
            app.getId()
        );
    }

    private String getCollegeName(Application app) {
        String college = app.getDeveloper().getAcademicCollege();
        return (college != null && !college.isEmpty()) ? college : "ProjectHub Developer Community";
    }

    // --- MAIN PDF BUILDER ---
    private ByteArrayInputStream buildProfessionalCertificate(String title, String name, String college, String bodyText, String projectTitle, String footerOrg, java.time.Instant dateInstant, Long certId) {
        // 1. Set Margins (Left, Right, Top, Bottom) to fit everything on one page
        // Landscape mode with slightly larger margins for the border
        Document document = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            // --- BORDER ---
            PdfContentByte canvas = writer.getDirectContent();
            Rectangle pageSize = document.getPageSize();
            
            // Outer Border (Gold/Orange style from sample)
            canvas.setLineWidth(5f);
            canvas.setColorStroke(new Color(218, 165, 32)); // GoldenRod
            canvas.rectangle(15, 15, pageSize.getWidth() - 30, pageSize.getHeight() - 30);
            canvas.stroke();
            
            // Inner Border (Dark Blue)
            canvas.setLineWidth(2f);
            canvas.setColorStroke(new Color(23, 37, 84)); // Dark Blue
            canvas.rectangle(25, 25, pageSize.getWidth() - 50, pageSize.getHeight() - 50);
            canvas.stroke();

            // --- FONTS ---
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 28, new Color(23, 37, 84)); 
            Font refFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            // Name font larger and bold
            Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 32, new Color(185, 28, 28)); 
            Font collegeFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.BLACK);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 14, Color.GRAY);
            Font projectFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.BLACK);
            
            // --- TOP SECTION (Logo & Ref No) ---
            PdfPTable topTable = new PdfPTable(2);
            topTable.setWidthPercentage(100);
            topTable.setSpacingBefore(20); 
            topTable.setWidths(new float[]{4f, 1f});

            // Brand/Logo
            // Using a placeholder text if image fails, but structured for image
            PdfPCell brandCell = new PdfPCell();
            brandCell.setBorder(Rectangle.NO_BORDER);
            brandCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            
             try {
                // Try to load logo
                URL logoUrl = getClass().getResource("/logo.png");
                if (logoUrl != null) {
                    Image logo = Image.getInstance(logoUrl);
                    logo.scaleToFit(100, 50);
                    brandCell.addElement(logo);
                } else {
                     // Fallback text if logo missing
                     brandCell.addElement(new Phrase("ProjectHub", headerFont));
                }
            } catch (Exception e) {
                 brandCell.addElement(new Phrase("ProjectHub", headerFont));
            }
            topTable.addCell(brandCell);

            // Ref No
            String dateStr = formatDate(dateInstant);
            String refNo = "C.No: PH-" + String.format("%06d", certId);
            Paragraph refPara = new Paragraph(refNo + "\nDate: " + dateStr, refFont);
            refPara.setAlignment(Element.ALIGN_RIGHT);
            
            PdfPCell refCell = new PdfPCell(refPara);
            refCell.setBorder(Rectangle.NO_BORDER);
            refCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            topTable.addCell(refCell);

            document.add(topTable);

            // --- CERTIFICATE BODY ---
            // Center alignment for everything

            Paragraph pTitle = new Paragraph(title, headerFont);
            pTitle.setAlignment(Element.ALIGN_CENTER);
            pTitle.setSpacingBefore(10f);
            pTitle.setSpacingAfter(20f);
            document.add(pTitle);

            // "This is to certify that" line
            Paragraph pSub = new Paragraph("This is to certify that", bodyFont);
            pSub.setAlignment(Element.ALIGN_CENTER);
            pSub.setSpacingAfter(10f);
            document.add(pSub);

            // Name
            Paragraph pName = new Paragraph(name.toUpperCase(), nameFont);
            pName.setAlignment(Element.ALIGN_CENTER);
            pName.setSpacingAfter(10f);
            document.add(pName);

            // College Name
            Paragraph pCollege = new Paragraph(college, collegeFont);
            pCollege.setAlignment(Element.ALIGN_CENTER);
            pCollege.setSpacingAfter(15f);
            document.add(pCollege);

            // Body Text
            Paragraph pBody = new Paragraph(bodyText, bodyFont);
            pBody.setAlignment(Element.ALIGN_CENTER);
            pBody.setSpacingAfter(10f);
            document.add(pBody);

            // Project Title
            Paragraph pProj = new Paragraph(projectTitle, projectFont);
            pProj.setAlignment(Element.ALIGN_CENTER);
            pProj.setSpacingAfter(15f);
            document.add(pProj);
            
            // Footer Org Text
            Paragraph pConducted = new Paragraph(footerOrg, bodyFont);
            pConducted.setAlignment(Element.ALIGN_CENTER);
            pConducted.setSpacingAfter(30f); 
            document.add(pConducted);

            // --- FOOTER SECTION (Signatures & QR) ---
            PdfPTable footerTable = new PdfPTable(3);
            footerTable.setWidthPercentage(90);
            footerTable.setSpacingBefore(10); 
            footerTable.setWidths(new float[]{1f, 1f, 1f});

            // 1. Admin Sign
            PdfPCell s1 = new PdfPCell(new Phrase("ProjectHub Admin\n(Authorized Signatory)", refFont));
            s1.setBorder(Rectangle.NO_BORDER); // No box, just text
            s1.setHorizontalAlignment(Element.ALIGN_CENTER);
            s1.setVerticalAlignment(Element.ALIGN_BOTTOM);
            footerTable.addCell(s1);

            // 2. QR Code (Center)
            PdfPCell qrCell = new PdfPCell();
            qrCell.setBorder(Rectangle.NO_BORDER);
            qrCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            qrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            
            try {
                // Use localhost for testing, update for production
                String verifyUrl = "http://localhost:8080/api/public/verify/certificate/" + certId;
                // String verifyUrl = "https://projecthub-backend-production.up.railway.app/api/public/verify/certificate/" + certId; 
                
                byte[] qrBytes = generateQRCodeImage(verifyUrl, 80, 80); // Slightly smaller to fit better
                Image qrImage = Image.getInstance(qrBytes);
                qrCell.addElement(qrImage);
                
                Paragraph scanText = new Paragraph("Scan to Verify", FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY));
                scanText.setAlignment(Element.ALIGN_CENTER);
                qrCell.addElement(scanText);
            } catch (Exception e) {
                qrCell.addElement(new Phrase("ID: " + certId));
            }
            footerTable.addCell(qrCell);

            // 3. Org Sign
            PdfPCell s3 = new PdfPCell(new Phrase("Organization Head\n(Project Mentor)", refFont));
            s3.setBorder(Rectangle.NO_BORDER); // No box
            s3.setHorizontalAlignment(Element.ALIGN_CENTER);
            s3.setVerticalAlignment(Element.ALIGN_BOTTOM);
            footerTable.addCell(s3);

            document.add(footerTable);

            document.close();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return new ByteArrayInputStream(out.toByteArray());
    }

    // --- HELPER: GENERATE QR CODE IMAGE ---
    private byte[] generateQRCodeImage(String text, int width, int height) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
        return pngOutputStream.toByteArray();
    }

    private String formatDate(java.time.Instant instant) {
        if (instant == null) return new SimpleDateFormat("dd MMM yyyy").format(new Date());
        Date date = Date.from(instant);
        return new SimpleDateFormat("dd MMM yyyy").format(date);
    }
}