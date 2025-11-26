@import dev.gaurav.dark.enums.PlatformType
@import java.time.Duration
@import java.time.Year

@param PlatformType platformType
@param String baseUrl
@param String verificationLinkORCode
@param Duration expireIn
@param String companyAddress = "Company Address, City, State 12345, Country"

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Verify Your Email Address</title>
    <style>
        body { margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif; background-color: #f5f5f7; } .hero-image { width: 100%; height: 250px; object-fit: cover; display: block; } .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; } .header { padding: 40px 40px 20px; } .logo { width: 40px; height: 40px; fill: #86868b; } .content { padding: 20px 40px 40px; } h1 { font-size: 28px; font-weight: 600; color: #1d1d1f; margin: 30px 0 20px; text-align: center; } p { font-size: 16px; line-height: 1.6; color: #1d1d1f; margin: 15px 0; } .verification-code { font-size: 36px; font-weight: 700; color: #1d1d1f; text-align: center; margin: 30px 0; letter-spacing: 4px; } .button { display: inline-block; padding: 14px 32px; background-color: #0071e3; color: #ffffff; text-decoration: none; border-radius: 8px; font-size: 16px; font-weight: 500; text-align: center; margin: 20px 0; } .button-container { text-align: center; } .info-section { background-color: #f5f5f7; padding: 20px; border-radius: 8px; margin: 20px 0; } .info-section h3 { font-size: 16px; font-weight: 600; color: #1d1d1f; margin: 0 0 10px; } .info-section p { font-size: 14px; margin: 5px 0; } .footer { padding: 20px 40px; background-color: #f5f5f7; text-align: center; font-size: 12px; color: #86868b; } .footer a { color: #0071e3; text-decoration: none; } .expiry-notice { font-size: 14px; color: #86868b; text-align: center; margin: 10px 0; } .info-box { background-color: #f8f9fa; border-left: 4px solid #667eea; padding: 15px; margin: 20px 0; border-radius: 4px; } .info-box p { margin: 0; font-size: 14px; color: #555555; } .divider { height: 1px; background-color: #e0e0e0; margin: 30px 0; } @media only screen and (max-width: 600px) { .content { padding: 30px 20px; } .hero-image { height: 200px; } }
    </style>
</head>
<body>
<div class="container">
    <img src="https://images.unsplash.com/photo-1556761175-b413da4baf72?w=600&h=250&fit=crop"
         alt="Welcome" class="hero-image">
    <div class="content">
        <h1>Verify your email address</h1>

        <p>Hello,</p>
        <p>Thank you for registering with our platform! We're excited to have you on board.</p>
        <p>You have selected this email address as your new account. To verify this email address belongs to you, please follow the instructions below:</p>

        @if(platformType == PlatformType.MOBILE)
            <div class="verification-code">${verificationLinkORCode}</div>
            <p class="expiry-notice">This code will expire in ${expireIn.toMinutes()} minutes after this email was sent.</p>
        @else
            <div class="button-container">
                <a href="${baseUrl + "/complete-registration/" + verificationLinkORCode}"
                   class="button">Verify Email Address</a>
                <p class="expiry-notice">This link will expire in ${expireIn.toHours()} hours after this email was sent.</p>
            </div>
        @endif

        <div class="info-box">
            <p><strong>⏱️ Quick verification:</strong> This will only take a few seconds and ensures that we can safely reach you through email for important account updates and notifications.</p>
        </div>

        <div class="divider"></div>
        <div class="info-section">
            <h3>Why you received this email</h3>
            <p>We require verification whenever an email address is used for a new account. Your account cannot be used until you verify it.</p>
        </div>
        <p style="font-size: 14px; color: #86868b;">
            <strong>🔒 Security Note:</strong> If you did not make this request, please disregard this email. No account will be created without verification.
        </p>
    </div>

    <div class="footer">
        <p>Kind regards,</p>
        <p style="font-weight: 700;">The Team</p>
        <div class="divider" style="margin: 20px auto; width: 80%;"></div>
        <p style="font-size: 12px;">This is an automated message, please do not reply to this email.</p>
        <p>Copyright © ${Year.now().getValue()} Your Company. All rights reserved.</p>
        <p>${companyAddress}</p>
    </div>
</div>
</body>
</html>