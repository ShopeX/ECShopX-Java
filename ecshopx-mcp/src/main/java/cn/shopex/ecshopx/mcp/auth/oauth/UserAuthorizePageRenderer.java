package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.config.McpPublicUrls;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * H5 vshop-style member authorize page for User MCP OAuth (self-built path B).
 * Visual reference: {@code ecshopx-vshop/src/subpages/auth/login}.{@code js,scss}.
 */
@Component
public class UserAuthorizePageRenderer {

	private static final String PRIMARY = "#d42f29";

	private final String loginFormAction;

	public UserAuthorizePageRenderer(McpProperties mcpProperties) {
		this.loginFormAction = McpPublicUrls.userMcpPath(mcpProperties) + "/oauth/authorize/login";
	}

	public String render(AuthorizeViewModel model) {
		String errorBlock = StringUtils.hasText(model.errorMessage())
				? "<div class=\"field-error\" role=\"alert\">" + AuthorizePageRenderer.escape(model.errorMessage()) + "</div>"
				: "";
		return """
				<!DOCTYPE html>
				<html lang="zh-CN">
				<head>
				  <meta charset="UTF-8"/>
				  <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"/>
				  <meta name="referrer" content="never"/>
				  <title>登录</title>
				  %s
				</head>
				<body>
				  <div class="page-auth-login" data-testid="user-mcp-login-page">
				    <div class="page-pad">
				      <div class="auth-hd">
				        <div class="title">登录</div>
				        <div class="desc">登录后授权 ECShopX User MCP</div>
				      </div>
				      <div class="auth-bd">
				        <form method="post" action="%s" data-testid="user-mcp-login-form" novalidate>
				          <input type="hidden" name="client_id" value="%s"/>
				          <input type="hidden" name="redirect_uri" value="%s"/>
				          <input type="hidden" name="state" value="%s"/>
				          <input type="hidden" name="code_challenge" value="%s"/>
				          <input type="hidden" name="code_challenge_method" value="%s"/>
				          <input type="hidden" name="response_type" value="code"/>
				          <div class="form-field">
				            <input class="field-control" id="mobile" name="mobile" type="tel" inputmode="numeric"
				                   autocomplete="tel" required maxlength="11" placeholder="请输入手机号"/>
				          </div>
				          <div class="form-field">
				            <input class="field-control" id="password" name="password" type="password"
				                   autocomplete="current-password" required placeholder="请输入密码"/>
				          </div>
				          %s
				          <div class="form-submit">
				            <button class="login-button" type="submit">登录</button>
				          </div>
				        </form>
				      </div>
				    </div>
				  </div>
				</body>
				</html>
				"""
				.formatted(
						sharedStyles(),
						AuthorizePageRenderer.escape(loginFormAction),
						AuthorizePageRenderer.escape(model.clientId()),
						AuthorizePageRenderer.escape(model.redirectUri()),
						AuthorizePageRenderer.escape(nullToEmpty(model.state())),
						AuthorizePageRenderer.escape(model.codeChallenge()),
						AuthorizePageRenderer.escape(nullToEmpty(model.codeChallengeMethod())),
						errorBlock);
	}

	public String renderSuccess(SuccessViewModel model) {
		return """
				<!DOCTYPE html>
				<html lang="zh-CN">
				<head>
				  <meta charset="UTF-8"/>
				  <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"/>
				  <meta name="referrer" content="never"/>
				  <title>授权成功</title>
				  %s
				</head>
				<body>
				  <div class="page-auth-login">
				    <div class="page-pad">
				      <div class="auth-hd">
				        <div class="title">授权成功</div>
				        <div class="desc">你可以关闭此页面，返回应用继续使用。</div>
				      </div>
				      <div class="auth-bd">
				        <div class="form-submit">
				          <a class="login-button btn-link" href="%s" data-testid="user-mcp-auth-done">完成</a>
				        </div>
				      </div>
				    </div>
				  </div>
				</body>
				</html>
				"""
				.formatted(sharedStyles(), AuthorizePageRenderer.escape(model.continueUrl()));
	}

	private static String sharedStyles() {
		return """
				<style>
				  :root { --color-primary: %s; }
				  * { box-sizing: border-box; }
				  html, body {
				    margin: 0;
				    padding: 0;
				    min-height: 100%%;
				    font-family: "PingFang SC", "Helvetica Neue", Helvetica, "Microsoft YaHei", Arial, sans-serif;
				    color: #111a34;
				    background: #fff;
				    -webkit-font-smoothing: antialiased;
				  }
				  .page-auth-login {
				    min-height: 100vh;
				    background: #fff;
				    display: flex;
				    flex-direction: column;
				  }
				  .page-pad { padding: 0 16px; width: 100%%; max-width: 480px; margin: 0 auto; }
				  .auth-hd { margin-top: 40px; }
				  .auth-hd .title {
				    color: #111a34;
				    font-size: 26px;
				    font-weight: 600;
				    line-height: 1.2;
				    margin: 0 0 12px;
				  }
				  .auth-hd .desc {
				    font-size: 14px;
				    color: #858b9c;
				    line-height: 1.4;
				  }
				  .auth-bd { margin-top: 48px; }
				  .form-field {
				    display: flex;
				    align-items: center;
				    border-bottom: 1px solid #e2e4ea;
				  }
				  .field-control {
				    display: block;
				    width: 100%%;
				    height: 52px;
				    padding: 12px 0;
				    border: none;
				    background: transparent;
				    color: #111a34;
				    font-size: 16px;
				    outline: none;
				    appearance: none;
				    -webkit-appearance: none;
				  }
				  .field-control::placeholder { color: #c5cad5; }
				  .field-error {
				    margin-top: 12px;
				    color: #f56c6c;
				    font-size: 13px;
				    line-height: 1.4;
				  }
				  .form-submit { margin-top: 48px; }
				  .login-button {
				    display: flex;
				    align-items: center;
				    justify-content: center;
				    width: 100%%;
				    height: 50px;
				    border: none;
				    border-radius: 50px;
				    background: var(--color-primary);
				    color: #fff;
				    font-size: 18px;
				    font-weight: 600;
				    cursor: pointer;
				    text-decoration: none;
				    line-height: 1;
				  }
				  .login-button:hover { opacity: 0.92; }
				  .btn-link { box-sizing: border-box; }
				</style>
				"""
				.formatted(PRIMARY);
	}

	private static String nullToEmpty(String value) {
		return value == null ? "" : value;
	}

	public record AuthorizeViewModel(
			String clientId,
			String redirectUri,
			String state,
			String codeChallenge,
			String codeChallengeMethod,
			String errorMessage) {
	}

	public record SuccessViewModel(String continueUrl) {
	}
}
