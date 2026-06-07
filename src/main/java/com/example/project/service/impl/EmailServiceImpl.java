package com.example.project.service.impl;

import com.example.project.dto.PaymentReceipt;
import com.example.project.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

// Builds and sends branded HTML emails asynchronously.
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

	private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
	private static final String APP_NAME = "WASAC/REG Utility Billing System";

	private final JavaMailSender mailSender;

	@Value("${app.mail.from}")
	private String from;

	@Value("${spring.mail.username:}")
	private String smtpUsername;

	@Value("${spring.mail.password:}")
	private String smtpPassword;

	@Override
	@Async("emailExecutor")
	public void sendNotification(String to, String subject, String customerName, String message) {
		if (!StringUtils.hasText(smtpUsername) || !StringUtils.hasText(smtpPassword)) {
			log.warn("Email not configured; skipping notification email to {}", to);
			return;
		}
		try {
			MimeMessage mime = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8");
			helper.setFrom(from);
			helper.setTo(to);
			helper.setSubject(subject);
			// Plain-text body keeps the line breaks; the HTML body turns them into <br> tags.
			helper.setText(message, buildHtml(customerName, message.replace("\n", "<br>")));
			mailSender.send(mime);
			log.info("Notification email sent to {}", to);
		} catch (Exception ex) {
			// Best-effort: never let an email failure roll back a billing/payment transaction.
			log.warn("Failed to send notification email to {}: {}", to, ex.getMessage());
		}
	}

	@Override
	@Async("emailExecutor")
	public void sendOtp(String to, String name, String otp, int expiryMinutes) {
		if (!StringUtils.hasText(smtpUsername) || !StringUtils.hasText(smtpPassword)) {
			log.warn("Email not configured; skipping OTP email to {}", to);
			return;
		}
		try {
			MimeMessage mime = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8");
			helper.setFrom(from);
			helper.setTo(to);
			helper.setSubject("Your " + APP_NAME + " verification code");
			String text = "Hello " + name + ", your verification code is " + otp
					+ ". It expires in " + expiryMinutes + " minutes.";
			helper.setText(text, buildOtpHtml(name, otp, expiryMinutes));
			mailSender.send(mime);
			log.info("OTP email sent to {}", to);
		} catch (Exception ex) {
			log.warn("Failed to send OTP email to {}: {}", to, ex.getMessage());
		}
	}

	@Override
	@Async("emailExecutor")
	public void sendPaymentReceipt(String to, PaymentReceipt receipt) {
		if (!StringUtils.hasText(smtpUsername) || !StringUtils.hasText(smtpPassword)) {
			log.warn("Email not configured; skipping payment receipt email to {}", to);
			return;
		}
		try {
			MimeMessage mime = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8");
			helper.setFrom(from);
			helper.setTo(to);
			helper.setSubject(receipt.fullyPaid()
					? "Payment received — your " + APP_NAME + " bill is fully paid"
					: "Payment received — balance remaining on your " + APP_NAME + " bill");
			helper.setText(buildPaymentPlainText(receipt), buildPaymentHtml(receipt));
			mailSender.send(mime);
			log.info("Payment receipt email sent to {}", to);
		} catch (Exception ex) {
			log.warn("Failed to send payment receipt email to {}: {}", to, ex.getMessage());
		}
	}

	private String buildPaymentPlainText(PaymentReceipt r) {
		StringBuilder sb = new StringBuilder();
		sb.append("Dear ").append(r.customerName()).append(",\n");
		sb.append("We received your payment of ").append(r.amountPaid().toPlainString())
				.append(" FRW for bill ").append(r.billReference()).append(" (").append(r.period()).append(").\n");
		if (r.fullyPaid()) {
			sb.append("Your bill is now fully paid. Thank you!\n");
		} else {
			sb.append("Paid so far: ").append(r.paidSoFar().toPlainString()).append(" FRW of ")
					.append(r.totalAmount().toPlainString()).append(" FRW. Remaining: ")
					.append(r.outstanding().toPlainString()).append(" FRW.\n");
			if (r.daysToPenalty() < 0) {
				sb.append("This bill is overdue by ").append(-r.daysToPenalty())
						.append(" day(s). Please pay now to avoid further penalties.\n");
			} else {
				sb.append("You have ").append(r.daysToPenalty())
						.append(" day(s) left to settle the balance (due ").append(r.dueDate())
						.append(") before a late penalty may apply.\n");
			}
		}
		return sb.toString();
	}

	/** Builds the detailed, branded payment-receipt email with a progress bar and penalty countdown. */
	private String buildPaymentHtml(PaymentReceipt r) {
		int pct = 100;
		if (r.totalAmount().signum() > 0) {
			pct = r.paidSoFar().multiply(java.math.BigDecimal.valueOf(100))
					.divide(r.totalAmount(), 0, java.math.RoundingMode.DOWN).intValue();
		}
		pct = Math.max(0, Math.min(100, pct));

		// Status pill (paid = green, partial = amber).
		String statusPill = r.fullyPaid()
				? pill("PAID IN FULL", "#dcfce7", "#166534")
				: pill("PARTIALLY PAID", "#fef3c7", "#92400e");

		// Countdown / status callout box.
		String callout;
		if (r.fullyPaid()) {
			callout = calloutBox("#ecfdf5", "#10b981", "#065f46",
					"&#9989; Your bill is fully settled. Thank you for paying on time!");
		} else if (r.daysToPenalty() < 0) {
			callout = calloutBox("#fef2f2", "#ef4444", "#991b1b", String.format(
					"&#9888;&#65039; This bill is <strong>overdue by %d day(s)</strong>. Please pay the remaining "
					+ "<strong>%s FRW</strong> immediately to avoid further late penalties.",
					-r.daysToPenalty(), r.outstanding().toPlainString()));
		} else {
			String accent = r.daysToPenalty() <= 5 ? "#f59e0b" : "#0891b2";
			String bg = r.daysToPenalty() <= 5 ? "#fffbeb" : "#ecfeff";
			String fg = r.daysToPenalty() <= 5 ? "#92400e" : "#155e75";
			callout = calloutBox(bg, accent, fg, String.format(
					"&#9203; You have <strong>%d day(s)</strong> left to settle the remaining "
					+ "<strong>%s FRW</strong> (due <strong>%s</strong>) before a late penalty may apply. "
					+ "Bills should be paid within 15 days of being issued.",
					r.daysToPenalty(), r.outstanding().toPlainString(), r.dueDate()));
		}

		return """
				<!DOCTYPE html>
				<html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"></head>
				<body style="margin:0; padding:0; background-color:#eef2f7; font-family:'Segoe UI', Roboto, Arial, sans-serif;">
				  <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background-color:#eef2f7; padding:32px 0;">
				    <tr><td align="center">
				      <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="max-width:560px; background:#ffffff; border-radius:18px; overflow:hidden; box-shadow:0 10px 30px rgba(2,6,23,0.10);">
				        <tr><td style="background:linear-gradient(135deg,#0369a1 0%%,#0891b2 100%%); padding:30px 40px; text-align:center;">
				          <div style="display:inline-block; width:52px; height:52px; line-height:52px; border-radius:14px; background:rgba(255,255,255,0.18); font-size:26px;">&#129534;</div>
				          <h1 style="margin:14px 0 2px; color:#ffffff; font-size:19px; font-weight:600;">%s</h1>
				          <p style="margin:0; color:#cfeffb; font-size:13px;">Payment Receipt</p>
				        </td></tr>
				        <tr><td style="padding:34px 40px 8px;">
				          <h2 style="margin:0 0 4px; color:#0f172a; font-size:17px;">Dear %s,</h2>
				          <p style="margin:0 0 22px; color:#64748b; font-size:14px;">We've received your payment. Here is your receipt for bill <strong>%s</strong> (%s).</p>
				          <div style="text-align:center; margin:0 0 6px;">
				            <span style="color:#94a3b8; font-size:13px;">Amount paid</span><br>
				            <span style="color:#0369a1; font-size:34px; font-weight:700;">%s FRW</span>
				          </div>
				          <div style="text-align:center; margin:0 0 22px;">%s</div>
				          <!-- progress -->
				          <div style="margin:0 0 6px; color:#475569; font-size:13px;">Paid %s of %s FRW (%d%%)</div>
				          <div style="background:#e2e8f0; border-radius:999px; height:14px; width:100%%;">
				            <div style="background:linear-gradient(90deg,#0369a1,#0891b2); width:%d%%; height:14px; border-radius:999px;"></div>
				          </div>
				        </td></tr>
				        <!-- details -->
				        <tr><td style="padding:18px 40px 6px;">
				          <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="font-size:14px; color:#334155;">
				            <tr><td style="padding:7px 0; border-bottom:1px solid #eef2f7; color:#64748b;">Bill reference</td><td style="padding:7px 0; border-bottom:1px solid #eef2f7; text-align:right; font-weight:600;">%s</td></tr>
				            <tr><td style="padding:7px 0; border-bottom:1px solid #eef2f7; color:#64748b;">Billing period</td><td style="padding:7px 0; border-bottom:1px solid #eef2f7; text-align:right; font-weight:600;">%s</td></tr>
				            <tr><td style="padding:7px 0; border-bottom:1px solid #eef2f7; color:#64748b;">Total bill</td><td style="padding:7px 0; border-bottom:1px solid #eef2f7; text-align:right; font-weight:600;">%s FRW</td></tr>
				            <tr><td style="padding:7px 0; border-bottom:1px solid #eef2f7; color:#64748b;">Remaining balance</td><td style="padding:7px 0; border-bottom:1px solid #eef2f7; text-align:right; font-weight:700; color:#0f172a;">%s FRW</td></tr>
				          </table>
				        </td></tr>
				        <!-- callout -->
				        <tr><td style="padding:18px 40px 30px;">%s</td></tr>
				        <tr><td style="background:#f8fafc; padding:18px 40px; text-align:center; border-top:1px solid #e2e8f0;">
				          <p style="margin:0; color:#94a3b8; font-size:12px; line-height:1.6;">This is an automated receipt from the %s.<br>&copy; 2026 WASAC/REG. All rights reserved.</p>
				        </td></tr>
				      </table>
				    </td></tr>
				  </table>
				</body></html>
				""".formatted(
						APP_NAME, r.customerName(), r.billReference(), r.period(),
						r.amountPaid().toPlainString(), statusPill,
						r.paidSoFar().toPlainString(), r.totalAmount().toPlainString(), pct, pct,
						r.billReference(), r.period(), r.totalAmount().toPlainString(),
						r.outstanding().toPlainString(), callout, APP_NAME);
	}

	private String pill(String text, String bg, String fg) {
		return "<span style=\"display:inline-block; padding:5px 14px; border-radius:999px; background:" + bg
				+ "; color:" + fg + "; font-size:12px; font-weight:700; letter-spacing:0.5px;\">" + text + "</span>";
	}

	private String calloutBox(String bg, String accent, String fg, String html) {
		return "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\"><tr>"
				+ "<td style=\"background:" + bg + "; border-left:4px solid " + accent
				+ "; border-radius:10px; padding:14px 16px; color:" + fg + "; font-size:14px; line-height:1.6;\">"
				+ html + "</td></tr></table>";
	}

	private String buildOtpHtml(String name, String otp, int expiryMinutes) {
		return """
				<!DOCTYPE html>
				<html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"></head>
				<body style="margin:0; padding:0; background-color:#eef2f7; font-family:'Segoe UI', Roboto, Arial, sans-serif;">
				  <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background-color:#eef2f7; padding:32px 0;">
				    <tr><td align="center">
				      <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="max-width:480px; background:#ffffff; border-radius:16px; overflow:hidden; box-shadow:0 8px 24px rgba(0,0,0,0.08);">
				        <tr><td style="background:linear-gradient(135deg,#0369a1 0%%,#0891b2 100%%); padding:32px 40px; text-align:center;">
				          <div style="display:inline-block; width:54px; height:54px; line-height:54px; border-radius:14px; background:rgba(255,255,255,0.18); font-size:26px;">&#128274;</div>
				          <h1 style="margin:16px 0 0; color:#ffffff; font-size:20px; font-weight:600;">%s</h1>
				        </td></tr>
				        <tr><td style="padding:36px 40px 24px;">
				          <h2 style="margin:0 0 10px; color:#0f172a; font-size:18px;">Verify your account</h2>
				          <p style="margin:0 0 24px; color:#475569; font-size:15px; line-height:1.6;">Hello %s, use the code below to verify your account and start using the system.</p>
				          <table role="presentation" width="100%%" cellpadding="0" cellspacing="0"><tr>
				            <td align="center" style="background:#f0f9ff; border:1px dashed #7dd3fc; border-radius:12px; padding:22px 0;">
				              <div style="color:#0369a1; font-size:34px; font-weight:700; letter-spacing:8px;">%s</div>
				            </td></tr></table>
				          <p style="margin:22px 0 0; color:#64748b; font-size:14px;">This code expires in <strong>%d minutes</strong>. If you didn't request it, ignore this email.</p>
				        </td></tr>
				        <tr><td style="background:#f8fafc; padding:18px 40px; text-align:center; border-top:1px solid #e2e8f0;">
				          <p style="margin:0; color:#94a3b8; font-size:12px;">&copy; 2026 WASAC/REG. All rights reserved.</p>
				        </td></tr>
				      </table>
				    </td></tr>
				  </table>
				</body></html>
				""".formatted(APP_NAME, name, otp, expiryMinutes);
	}

	private String buildHtml(String customerName, String message) {
		return """
				<!DOCTYPE html>
				<html lang="en">
				<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"></head>
				<body style="margin:0; padding:0; background-color:#eef2f7; font-family:'Segoe UI', Roboto, Arial, sans-serif;">
				  <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background-color:#eef2f7; padding:32px 0;">
				    <tr><td align="center">
				      <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="max-width:520px; background:#ffffff; border-radius:16px; overflow:hidden; box-shadow:0 8px 24px rgba(0,0,0,0.08);">
				        <tr><td style="background:linear-gradient(135deg,#0369a1 0%%,#0891b2 100%%); padding:32px 40px; text-align:center;">
				          <div style="display:inline-block; width:54px; height:54px; line-height:54px; border-radius:14px; background:rgba(255,255,255,0.18); font-size:26px;">&#128167;</div>
				          <h1 style="margin:16px 0 0; color:#ffffff; font-size:20px; font-weight:600;">%s</h1>
				        </td></tr>
				        <tr><td style="padding:36px 40px 28px;">
				          <h2 style="margin:0 0 14px; color:#0f172a; font-size:18px;">Dear %s,</h2>
				          <p style="margin:0; color:#475569; font-size:15px; line-height:1.7;">%s</p>
				        </td></tr>
				        <tr><td style="background:#f8fafc; padding:20px 40px; text-align:center; border-top:1px solid #e2e8f0;">
				          <p style="margin:0; color:#94a3b8; font-size:12px; line-height:1.6;">
				            This is an automated message from the %s.<br>&copy; 2026 WASAC. All rights reserved.
				          </p>
				        </td></tr>
				      </table>
				    </td></tr>
				  </table>
				</body>
				</html>
				""".formatted(APP_NAME, customerName, message, APP_NAME);
	}
}
