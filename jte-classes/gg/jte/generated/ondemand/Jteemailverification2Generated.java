package gg.jte.generated.ondemand;
import dev.gaurav.dark.enums.PlatformType;
import java.time.Duration;
import java.time.Year;
@SuppressWarnings("unchecked")
public final class Jteemailverification2Generated {
	public static final String JTE_NAME = "email-verification2.jte";
	public static final int[] JTE_LINE_INFO = {0,0,1,2,4,4,4,4,31,31,31,32,32,32,33,33,33,34,34,36,36,36,36,36,36,36,36,36,38,38,38,40,40,61,61,61,62,62,62,66,66,66,4,5,6,7,8,8,8,8};
	public static void render(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, PlatformType platformType, String baseUrl, String verificationLinkORCode, Duration expireIn, String companyAddress) {
		jteOutput.writeContent("\n<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n    <meta charset=\"UTF-8\">\n    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n    <title>Verify Your Email Address</title>\n    <style>\n        body { margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif; background-color: #f5f5f7; } .hero-image { width: 100%; height: 250px; object-fit: cover; display: block; } .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; } .header { padding: 40px 40px 20px; } .logo { width: 40px; height: 40px; fill: #86868b; } .content { padding: 20px 40px 40px; } h1 { font-size: 28px; font-weight: 600; color: #1d1d1f; margin: 30px 0 20px; text-align: center; } p { font-size: 16px; line-height: 1.6; color: #1d1d1f; margin: 15px 0; } .verification-code { font-size: 36px; font-weight: 700; color: #1d1d1f; text-align: center; margin: 30px 0; letter-spacing: 4px; } .button { display: inline-block; padding: 14px 32px; background-color: #0071e3; color: #ffffff; text-decoration: none; border-radius: 8px; font-size: 16px; font-weight: 500; text-align: center; margin: 20px 0; } .button-container { text-align: center; } .info-section { background-color: #f5f5f7; padding: 20px; border-radius: 8px; margin: 20px 0; } .info-section h3 { font-size: 16px; font-weight: 600; color: #1d1d1f; margin: 0 0 10px; } .info-section p { font-size: 14px; margin: 5px 0; } .footer { padding: 20px 40px; background-color: #f5f5f7; text-align: center; font-size: 12px; color: #86868b; } .footer a { color: #0071e3; text-decoration: none; } .expiry-notice { font-size: 14px; color: #86868b; text-align: center; margin: 10px 0; } .info-box { background-color: #f8f9fa; border-left: 4px solid #667eea; padding: 15px; margin: 20px 0; border-radius: 4px; } .info-box p { margin: 0; font-size: 14px; color: #555555; } .divider { height: 1px; background-color: #e0e0e0; margin: 30px 0; } @media only screen and (max-width: 600px) { .content { padding: 30px 20px; } .hero-image { height: 200px; } }\n    </style>\n</head>\n<body>\n<div class=\"container\">\n    <img src=\"https://images.unsplash.com/photo-1556761175-b413da4baf72?w=600&h=250&fit=crop\"\n         alt=\"Welcome\" class=\"hero-image\">\n    <div class=\"content\">\n        <h1>Verify your email address</h1>\n\n        <p>Hello,</p>\n        <p>Thank you for registering with our platform! We're excited to have you on board.</p>\n        <p>You have selected this email address as your new account. To verify this email address belongs to you, please follow the instructions below:</p>\n\n        ");
		if (platformType == PlatformType.MOBILE) {
			jteOutput.writeContent("\n            <div class=\"verification-code\">");
			jteOutput.setContext("div", null);
			jteOutput.writeUserContent(verificationLinkORCode);
			jteOutput.writeContent("</div>\n            <p class=\"expiry-notice\">This code will expire in ");
			jteOutput.setContext("p", null);
			jteOutput.writeUserContent(expireIn.toMinutes());
			jteOutput.writeContent(" minutes after this email was sent.</p>\n        ");
		} else {
			jteOutput.writeContent("\n            <div class=\"button-container\">\n                <a");
			var __jte_html_attribute_0 = baseUrl + "/verify-email/" + verificationLinkORCode;
			if (gg.jte.runtime.TemplateUtils.isAttributeRendered(__jte_html_attribute_0)) {
				jteOutput.writeContent(" href=\"");
				jteOutput.setContext("a", "href");
				jteOutput.writeUserContent(__jte_html_attribute_0);
				jteOutput.setContext("a", null);
				jteOutput.writeContent("\"");
			}
			jteOutput.writeContent("\n                   class=\"button\">Verify Email Address</a>\n                <p class=\"expiry-notice\">This link will expire in ");
			jteOutput.setContext("p", null);
			jteOutput.writeUserContent(expireIn.toHours());
			jteOutput.writeContent(" hours after this email was sent.</p>\n            </div>\n        ");
		}
		jteOutput.writeContent("\n\n        <div class=\"info-box\">\n            <p><strong>⏱️ Quick verification:</strong> This will only take a few seconds and ensures that we can safely reach you through email for important account updates and notifications.</p>\n        </div>\n\n        <div class=\"divider\"></div>\n        <div class=\"info-section\">\n            <h3>Why you received this email</h3>\n            <p>We require verification whenever an email address is used for a new account. Your account cannot be used until you verify it.</p>\n        </div>\n        <p style=\"font-size: 14px; color: #86868b;\">\n            <strong>🔒 Security Note:</strong> If you did not make this request, please disregard this email. No account will be created without verification.\n        </p>\n    </div>\n\n    <div class=\"footer\">\n        <p>Kind regards,</p>\n        <p style=\"font-weight: 700;\">The Team</p>\n        <div class=\"divider\" style=\"margin: 20px auto; width: 80%;\"></div>\n        <p style=\"font-size: 12px;\">This is an automated message, please do not reply to this email.</p>\n        <p>Copyright © ");
		jteOutput.setContext("p", null);
		jteOutput.writeUserContent(Year.now().getValue());
		jteOutput.writeContent(" Your Company. All rights reserved.</p>\n        <p>");
		jteOutput.setContext("p", null);
		jteOutput.writeUserContent(companyAddress);
		jteOutput.writeContent("</p>\n    </div>\n</div>\n</body>\n</html>");
	}
	public static void renderMap(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, java.util.Map<String, Object> params) {
		PlatformType platformType = (PlatformType)params.get("platformType");
		String baseUrl = (String)params.get("baseUrl");
		String verificationLinkORCode = (String)params.get("verificationLinkORCode");
		Duration expireIn = (Duration)params.get("expireIn");
		String companyAddress = (String)params.getOrDefault("companyAddress", "Company Address, City, State 12345, Country");
		render(jteOutput, jteHtmlInterceptor, platformType, baseUrl, verificationLinkORCode, expireIn, companyAddress);
	}
}
