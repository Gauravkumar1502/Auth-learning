@import dev.gaurav.dark.enums.PlatformType
@import java.time.Year

@param String username
@param PlatformType platformType
@param String verificationToken
@param int expiryHours
@param String companyAddress = "Company Address, City, State 12345, Country"

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Verify Your Email Address</title>
    <style>
        body {
            margin: 0;
            padding: 0;
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
            background-color: #f5f5f7;
        }
        .container {
            max-width: 600px;
            margin: 0 auto;
            background-color: #ffffff;
        }
        .header {
            padding: 40px 40px 20px;
        }
        .logo {
            width: 40px;
            height: 40px;
            fill: #86868b;
        }
        .content {
            padding: 20px 40px 40px;
        }
        h1 {
            font-size: 28px;
            font-weight: 600;
            color: #1d1d1f;
            margin: 30px 0 20px;
            text-align: center;
        }
        p {
            font-size: 16px;
            line-height: 1.6;
            color: #1d1d1f;
            margin: 15px 0;
        }
        .verification-code {
            font-size: 36px;
            font-weight: 700;
            color: #1d1d1f;
            text-align: center;
            margin: 30px 0;
            letter-spacing: 4px;
        }
        .button {
            display: inline-block;
            padding: 14px 32px;
            background-color: #0071e3;
            color: #ffffff;
            text-decoration: none;
            border-radius: 8px;
            font-size: 16px;
            font-weight: 500;
            text-align: center;
            margin: 20px 0;
        }
        .button-container {
            text-align: center;
        }
        .info-section {
            background-color: #f5f5f7;
            padding: 20px;
            border-radius: 8px;
            margin: 20px 0;
        }
        .info-section h3 {
            font-size: 16px;
            font-weight: 600;
            color: #1d1d1f;
            margin: 0 0 10px;
        }
        .info-section p {
            font-size: 14px;
            margin: 5px 0;
        }
        .footer {
            padding: 20px 40px;
            background-color: #f5f5f7;
            text-align: center;
            font-size: 12px;
            color: #86868b;
        }
        .footer a {
            color: #0071e3;
            text-decoration: none;
        }
        .expiry-notice {
            font-size: 14px;
            color: #86868b;
            text-align: center;
            margin: 10px 0;
        }
    </style>
</head>
<body>
<div class="container">
    <div class="header">
        <svg class="logo" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
        </svg>
    </div>

    <div class="content">
        <h1>Verify your email address</h1>

        <p>Hello ${username},</p>

        <p>You have selected this email address as your new account. To verify this email address belongs to you, enter the code below on the email verification page:</p>

        <div class="verification-code">${verificationCode}</div>

        <p class="expiry-notice">This code will expire in ${expiryHours} hours after this email was sent.</p>

        <div class="button-container">
            <a href="${verificationLink}" class="button">Verify Email Address</a>
        </div>

        <div class="info-section">
            <h3>Why you received this email</h3>
            <p>We require verification whenever an email address is used for a new account. Your account cannot be used until you verify it.</p>
        </div>

        <p style="font-size: 14px; color: #86868b;">If you did not make this request, please disregard this email. No account will be created without verification.</p>

        <p>Kind regards,<br>The Support Team</p>
    </div>

    <div class="footer">
        <p>
            <a href="#">Support</a> |
            <a href="#">Privacy Policy</a> |
            <a href="#">Terms of Service</a>
        </p>
        <p>Copyright © ${Year.now().getValue()} Your Company. All rights reserved.</p>
        <p>${companyAddress}</p>
    </div>
</div>
</body>
</html>