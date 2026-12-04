package cn.shopex.ecshopx.mcp.auth.oauth;

import cn.shopex.ecshopx.mcp.config.McpProperties;
import cn.shopex.ecshopx.mcp.config.McpPublicUrls;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * H5 vshop-style member authorize page for User MCP OAuth (self-built path B).
 * Field switching mirrors {@code ecshopx-vshop/src/subpages/auth/login.js}:
 * accountMode mobile|email × loginType password|code.
 */
@Component
public class UserAuthorizePageRenderer {

	private static final String PRIMARY = "#111a34";

	private final String loginFormAction;

	private final String imageCodeUrl;

	private final String smsCodeUrl;

	private final String emailCodeUrl;

	public UserAuthorizePageRenderer(McpProperties mcpProperties) {
		String mcpPath = McpPublicUrls.userMcpPath(mcpProperties);
		this.loginFormAction = mcpPath + "/oauth/authorize/login";
		this.imageCodeUrl = mcpPath + "/oauth/authorize/image-code";
		this.smsCodeUrl = mcpPath + "/oauth/authorize/sms-code";
		this.emailCodeUrl = mcpPath + "/oauth/authorize/email-code";
	}

	public String render(AuthorizeViewModel model) {
		String errorBlock = StringUtils.hasText(model.errorMessage())
				? "<div class=\"field-error\" id=\"form-error\" role=\"alert\">"
						+ AuthorizePageRenderer.escape(model.errorMessage()) + "</div>"
				: "<div class=\"field-error\" id=\"form-error\" role=\"alert\" hidden></div>";
		return """
				<!DOCTYPE html>
				<html lang="zh-CN">
				<head>
				  <meta charset="UTF-8"/>
				  <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"/>
				  <meta name="referrer" content="never"/>
				  <title>欢迎登录</title>
				  %s
				</head>
				<body>
				  <div class="page-auth-login is-password-login" data-testid="user-mcp-login-page" id="page-root">
				    <div class="page-pad">
				      <div class="auth-hd">
				        <div class="title">欢迎登录</div>
				        <div class="desc">登录后授权 ECShopX User MCP</div>
				      </div>
				      <div class="auth-bd">
				        <div class="login-tabs" role="tablist">
				          <button type="button" class="login-tab is-active" data-account="mobile" role="tab">手机号登录</button>
				          <button type="button" class="login-tab" data-account="email" role="tab">邮箱登录</button>
				        </div>
				        <form method="post" action="%s" data-testid="user-mcp-login-form" id="login-form" novalidate>
				          <input type="hidden" name="client_id" id="client_id" value="%s"/>
				          <input type="hidden" name="redirect_uri" id="redirect_uri" value="%s"/>
				          <input type="hidden" name="state" value="%s"/>
				          <input type="hidden" name="code_challenge" value="%s"/>
				          <input type="hidden" name="code_challenge_method" value="%s"/>
				          <input type="hidden" name="response_type" value="code"/>
				          <input type="hidden" name="account_mode" id="account_mode" value="mobile"/>
				          <input type="hidden" name="check_type" id="check_type" value="password"/>

				          <div id="panel-mobile" class="account-panel">
				            <div class="form-field">
				              <input class="field-control" id="mobile" name="mobile" type="tel" inputmode="numeric"
				                     autocomplete="tel" maxlength="11" placeholder="请输入您的手机号码"/>
				            </div>
				            <div class="form-field mode-password">
				              <input class="field-control" id="password-mobile" name="password" type="password"
				                     autocomplete="current-password" placeholder="密码需由6-16位数字或字母组成"/>
				            </div>
				            <div class="form-field mode-code is-hidden">
				              <input class="field-control" id="yzm-mobile" type="text" maxlength="8"
				                     autocomplete="off" placeholder="请输入图形验证码"/>
				              <button type="button" class="captcha-btn" data-refresh-captcha aria-label="刷新图形验证码">
				                <img class="captcha-img" alt="captcha"/>
				              </button>
				            </div>
				            <div class="form-field mode-code is-hidden">
				              <input class="field-control" id="vcode-mobile" name="vcode" type="text" inputmode="numeric"
				                     maxlength="8" autocomplete="one-time-code" placeholder="请输入验证码"/>
				              <button type="button" class="send-code-btn" data-send-code>获取验证码</button>
				            </div>
				          </div>

				          <div id="panel-email" class="account-panel is-hidden">
				            <div class="form-field">
				              <input class="field-control" id="email" name="email" type="email"
				                     autocomplete="email" placeholder="请输入您的邮箱"/>
				            </div>
				            <div class="form-field mode-password">
				              <input class="field-control" id="password-email" type="password"
				                     autocomplete="current-password" placeholder="密码需由6-16位数字或字母组成"/>
				            </div>
				            <div class="form-field mode-code is-hidden">
				              <input class="field-control" id="yzm-email" type="text" maxlength="8"
				                     autocomplete="off" placeholder="请输入图形验证码"/>
				              <button type="button" class="captcha-btn" data-refresh-captcha aria-label="刷新图形验证码">
				                <img class="captcha-img" alt="captcha"/>
				              </button>
				            </div>
				            <div class="form-field mode-code is-hidden">
				              <input class="field-control" id="vcode-email" type="text" inputmode="numeric"
				                     maxlength="8" autocomplete="one-time-code" placeholder="请输入邮箱验证码"/>
				              <button type="button" class="send-code-btn" data-send-code>获取验证码</button>
				            </div>
				          </div>

				          <div class="form-links">
				            <button type="button" class="link-btn" id="toggle-login-type">验证码登录</button>
				          </div>
				          %s
				          <div class="form-submit">
				            <button class="login-button" type="submit" id="submit-btn">登录</button>
				          </div>
				        </form>
				      </div>
				    </div>
				  </div>
				  <script>
				  (function () {
				    var endpoints = {
				      imageCode: %s,
				      smsCode: %s,
				      emailCode: %s
				    };
				    var state = {
				      accountMode: 'mobile',
				      loginType: 'password',
				      imageToken: '',
				      cooldown: 0,
				      timer: null
				    };
				    var pageRoot = document.getElementById('page-root');
				    var form = document.getElementById('login-form');
				    var accountModeInput = document.getElementById('account_mode');
				    var checkTypeInput = document.getElementById('check_type');
				    var formError = document.getElementById('form-error');
				    var toggleBtn = document.getElementById('toggle-login-type');
				    var clientId = document.getElementById('client_id').value;
				    var redirectUri = document.getElementById('redirect_uri').value;
				    var panelMobile = document.getElementById('panel-mobile');
				    var panelEmail = document.getElementById('panel-email');

				    function showError(msg) {
				      formError.hidden = !msg;
				      formError.textContent = msg || '';
				    }

				    function qs(params) {
				      return Object.keys(params).map(function (k) {
				        return encodeURIComponent(k) + '=' + encodeURIComponent(params[k]);
				      }).join('&');
				    }

				    function activePanel() {
				      return state.accountMode === 'email' ? panelEmail : panelMobile;
				    }

				    function syncCheckType() {
				      if (state.loginType === 'password') {
				        checkTypeInput.value = 'password';
				      } else if (state.accountMode === 'email') {
				        checkTypeInput.value = 'email_otp';
				      } else {
				        checkTypeInput.value = 'mobile';
				      }
				      accountModeInput.value = state.accountMode;
				    }

				    function setDisabledInputs() {
				      // Only the visible panel's password/vcode should submit.
				      document.getElementById('password-mobile').disabled = !(state.accountMode === 'mobile' && state.loginType === 'password');
				      document.getElementById('password-email').disabled = !(state.accountMode === 'email' && state.loginType === 'password');
				      document.getElementById('vcode-mobile').disabled = !(state.accountMode === 'mobile' && state.loginType === 'code');
				      document.getElementById('vcode-email').disabled = !(state.accountMode === 'email' && state.loginType === 'code');
				      document.getElementById('mobile').disabled = state.accountMode !== 'mobile';
				      document.getElementById('email').disabled = state.accountMode !== 'email';

				      // Shared name=password / name=vcode: copy active values onto enabled fields.
				      if (state.accountMode === 'email' && state.loginType === 'password') {
				        document.getElementById('password-email').setAttribute('name', 'password');
				        document.getElementById('password-mobile').removeAttribute('name');
				      } else if (state.accountMode === 'mobile' && state.loginType === 'password') {
				        document.getElementById('password-mobile').setAttribute('name', 'password');
				        document.getElementById('password-email').removeAttribute('name');
				      } else {
				        document.getElementById('password-mobile').removeAttribute('name');
				        document.getElementById('password-email').removeAttribute('name');
				      }
				      if (state.accountMode === 'email' && state.loginType === 'code') {
				        document.getElementById('vcode-email').setAttribute('name', 'vcode');
				        document.getElementById('vcode-mobile').removeAttribute('name');
				      } else if (state.accountMode === 'mobile' && state.loginType === 'code') {
				        document.getElementById('vcode-mobile').setAttribute('name', 'vcode');
				        document.getElementById('vcode-email').removeAttribute('name');
				      } else {
				        document.getElementById('vcode-mobile').removeAttribute('name');
				        document.getElementById('vcode-email').removeAttribute('name');
				      }
				    }

				    function renderMode() {
				      panelMobile.classList.toggle('is-hidden', state.accountMode !== 'mobile');
				      panelEmail.classList.toggle('is-hidden', state.accountMode !== 'email');
				      pageRoot.classList.toggle('is-password-login', state.loginType === 'password');
				      pageRoot.classList.toggle('is-code-login', state.loginType === 'code');
				      document.querySelectorAll('.login-tab').forEach(function (tab) {
				        tab.classList.toggle('is-active', tab.getAttribute('data-account') === state.accountMode);
				      });
				      document.querySelectorAll('.mode-password').forEach(function (el) {
				        el.classList.toggle('is-hidden', state.loginType !== 'password');
				      });
				      document.querySelectorAll('.mode-code').forEach(function (el) {
				        el.classList.toggle('is-hidden', state.loginType !== 'code');
				      });
				      toggleBtn.textContent = state.loginType === 'password' ? '验证码登录' : '密码登录';
				      setDisabledInputs();
				      syncCheckType();
				      if (state.loginType === 'code') {
				        refreshCaptcha();
				      }
				    }

				    function clearSensitiveFields() {
				      ['password-mobile', 'password-email', 'yzm-mobile', 'yzm-email', 'vcode-mobile', 'vcode-email']
				        .forEach(function (id) {
				          var el = document.getElementById(id);
				          if (el) el.value = '';
				        });
				      state.imageToken = '';
				    }

				    function applyCaptchaSrc(img, imageSrc, imageData) {
				      if (img._blobUrl) {
				        try { URL.revokeObjectURL(img._blobUrl); } catch (e) {}
				        img._blobUrl = null;
				      }
				      if (imageSrc) {
				        img.src = imageSrc;
				        return;
				      }
				      if (!imageData) {
				        img.removeAttribute('src');
				        return;
				      }
				      // Fallback for environments that block data: URLs on <img>.
				      try {
				        var raw = String(imageData);
				        var base64 = raw.indexOf('base64,') >= 0 ? raw.split('base64,')[1] : raw;
				        var bin = atob(base64);
				        var bytes = new Uint8Array(bin.length);
				        for (var i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
				        var blob = new Blob([bytes], { type: 'image/png' });
				        img._blobUrl = URL.createObjectURL(blob);
				        img.src = img._blobUrl;
				      } catch (e) {
				        img.src = imageData;
				      }
				    }

				    var captchaSeq = 0;
				    function refreshCaptcha() {
				      var seq = ++captchaSeq;
				      var url = endpoints.imageCode + '?' + qs({
				        client_id: clientId,
				        redirect_uri: redirectUri,
				        type: 'login'
				      });
				      fetch(url, { credentials: 'same-origin' })
				        .then(function (r) { return r.json(); })
				        .then(function (body) {
				          if (seq !== captchaSeq) {
				            return;
				          }
				          if (!body || body.code !== 200 || !body.data) {
				            throw new Error((body && body.msg) || '获取图形验证码失败');
				          }
				          state.imageToken = body.data.imageToken;
				          activePanel().querySelectorAll('.captcha-img').forEach(function (img) {
				            applyCaptchaSrc(img, body.data.imageSrc, body.data.imageData);
				          });
				        })
				        .catch(function (err) {
				          if (seq !== captchaSeq) {
				            return;
				          }
				          showError(err.message || '获取图形验证码失败');
				        });
				    }

				    function startCooldown(btn) {
				      state.cooldown = 60;
				      document.querySelectorAll('[data-send-code]').forEach(function (el) {
				        el.disabled = true;
				        el.textContent = state.cooldown + 's';
				      });
				      if (state.timer) clearInterval(state.timer);
				      state.timer = setInterval(function () {
				        state.cooldown -= 1;
				        if (state.cooldown <= 0) {
				          clearInterval(state.timer);
				          state.timer = null;
				          document.querySelectorAll('[data-send-code]').forEach(function (el) {
				            el.disabled = false;
				            el.textContent = '获取验证码';
				          });
				          return;
				        }
				        document.querySelectorAll('[data-send-code]').forEach(function (el) {
				          el.textContent = state.cooldown + 's';
				        });
				      }, 1000);
				    }

				    function currentYzm() {
				      return state.accountMode === 'email'
				        ? document.getElementById('yzm-email').value.trim()
				        : document.getElementById('yzm-mobile').value.trim();
				    }

				    function sendCode() {
				      showError('');
				      var yzm = currentYzm();
				      if (!yzm) {
				        showError('请输入图形验证码');
				        return;
				      }
				      if (!state.imageToken) {
				        showError('请先获取图形验证码');
				        refreshCaptcha();
				        return;
				      }
				      if (state.accountMode === 'mobile') {
				        var mobile = document.getElementById('mobile').value.trim();
				        if (!/^1\\d{10}$/.test(mobile)) {
				          showError('请输入正确的手机号');
				          return;
				        }
				        var smsUrl = endpoints.smsCode + '?' + qs({
				          client_id: clientId,
				          redirect_uri: redirectUri,
				          mobile: mobile,
				          token: state.imageToken,
				          yzm: yzm
				        });
				        fetch(smsUrl, { credentials: 'same-origin' })
				          .then(function (r) { return r.json().then(function (b) { return { ok: r.ok, body: b }; }); })
				          .then(function (res) {
				            if (!res.ok || !res.body || res.body.code !== 200) {
				              throw new Error((res.body && res.body.msg) || '短信发送失败');
				            }
				            // Align with H5 login.js handleTimerStart: success only starts cooldown.
				            startCooldown();
				          })
				          .catch(function (err) {
				            showError(err.message || '短信发送失败');
				            // Align with H5: refresh image on failure; keep typed yzm for re-edit.
				            refreshCaptcha();
				          });
				        return;
				      }
				      var email = document.getElementById('email').value.trim();
				      if (!email || email.indexOf('@') < 0) {
				        showError('请输入正确的邮箱');
				        return;
				      }
				      var body = qs({
				        client_id: clientId,
				        redirect_uri: redirectUri,
				        email: email,
				        token: state.imageToken,
				        yzm: yzm
				      });
				      fetch(endpoints.emailCode, {
				        method: 'POST',
				        credentials: 'same-origin',
				        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
				        body: body
				      })
				        .then(function (r) { return r.json().then(function (b) { return { ok: r.ok, body: b }; }); })
				        .then(function (res) {
				          if (!res.ok || !res.body || res.body.code !== 200) {
				            throw new Error((res.body && res.body.msg) || '邮箱验证码发送失败');
				          }
				          // Align with H5 handleEmailLoginTimerStart: clear yzm + refresh after success.
				          startCooldown();
				          document.getElementById('yzm-email').value = '';
				          refreshCaptcha();
				        })
				        .catch(function (err) {
				          showError(err.message || '邮箱验证码发送失败');
				          refreshCaptcha();
				        });
				    }

				    document.querySelectorAll('.login-tab').forEach(function (tab) {
				      tab.addEventListener('click', function () {
				        state.accountMode = tab.getAttribute('data-account');
				        clearSensitiveFields();
				        renderMode();
				      });
				    });
				    toggleBtn.addEventListener('click', function () {
				      state.loginType = state.loginType === 'password' ? 'code' : 'password';
				      clearSensitiveFields();
				      renderMode();
				    });
				    document.querySelectorAll('[data-refresh-captcha]').forEach(function (btn) {
				      btn.addEventListener('click', refreshCaptcha);
				    });
				    document.querySelectorAll('[data-send-code]').forEach(function (btn) {
				      btn.addEventListener('click', sendCode);
				    });
				    form.addEventListener('submit', function () {
				      setDisabledInputs();
				      syncCheckType();
				    });
				    renderMode();
				  })();
				  </script>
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
						errorBlock,
						jsString(imageCodeUrl),
						jsString(smsCodeUrl),
						jsString(emailCodeUrl));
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

	private static String jsString(String value) {
		return "\"" + AuthorizePageRenderer.escape(value).replace("\"", "\\\"") + "\"";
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
				  [hidden], .is-hidden { display: none !important; }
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
				  .auth-bd { margin-top: 36px; }
				  .login-tabs {
				    display: flex;
				    gap: 28px;
				    margin-bottom: 20px;
				  }
				  .login-tab {
				    border: none;
				    background: transparent;
				    padding: 0 0 10px;
				    font-size: 16px;
				    color: #858b9c;
				    cursor: pointer;
				  }
				  .login-tab.is-active {
				    color: #111a34;
				    font-weight: 600;
				    border-bottom: 3px solid #111a34;
				  }
				  .form-field {
				    display: flex;
				    align-items: center;
				    border-bottom: 1px solid #e2e4ea;
				    gap: 8px;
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
				  .captcha-btn {
				    border: none;
				    background: transparent;
				    padding: 0;
				    cursor: pointer;
				    flex: 0 0 auto;
				  }
				  .captcha-btn img, .captcha-img {
				    display: block;
				    height: 36px;
				    width: 110px;
				    object-fit: contain;
				    background: #f5f6f8;
				    border-radius: 4px;
				  }
				  .send-code-btn {
				    flex: 0 0 auto;
				    border: none;
				    background: transparent;
				    color: #111a34;
				    font-size: 14px;
				    white-space: nowrap;
				    cursor: pointer;
				    padding: 0 4px;
				  }
				  .send-code-btn:disabled { color: #c5cad5; cursor: default; }
				  .form-links {
				    display: flex;
				    justify-content: flex-start;
				    margin-top: 16px;
				  }
				  .link-btn {
				    border: none;
				    background: transparent;
				    color: #858b9c;
				    font-size: 14px;
				    cursor: pointer;
				    padding: 0;
				  }
				  .field-error {
				    margin-top: 12px;
				    color: #f56c6c;
				    font-size: 13px;
				    line-height: 1.4;
				  }
				  .form-submit { margin-top: 40px; }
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
