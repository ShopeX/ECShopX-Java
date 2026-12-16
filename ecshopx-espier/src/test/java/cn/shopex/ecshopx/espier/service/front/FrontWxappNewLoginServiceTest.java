package cn.shopex.ecshopx.espier.service.front;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.members.service.h5.H5LoginOrchestrator;
import cn.shopex.ecshopx.members.service.h5.dto.H5LoginAttemptResult;
import cn.shopex.ecshopx.members.service.h5.prelogin.H5AliappPreLoginService;
import cn.shopex.ecshopx.members.service.h5.prelogin.H5WxappPreLoginService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
class FrontWxappNewLoginServiceTest {

	@Test
	void login_local_forwardsDistributorAndSalespersonInCredentials() {
		H5WxappPreLoginService wxappPreLogin = mock(H5WxappPreLoginService.class);
		H5AliappPreLoginService aliappPreLogin = mock(H5AliappPreLoginService.class);
		H5LoginOrchestrator orchestrator = mock(H5LoginOrchestrator.class);
		when(orchestrator.attempt(any()))
				.thenReturn(new H5LoginAttemptResult(true, "dummy-jwt", false));

		FrontWxappNewLoginService service =
				new FrontWxappNewLoginService(wxappPreLogin, aliappPreLogin, orchestrator);

		HttpServletRequest request = mock(HttpServletRequest.class);
		when(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID)).thenReturn(100L);

		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("auth_type", "local");
		merged.put("username", "13800138000");
		merged.put("password", "secret");
		merged.put("auto_register", 1);
		merged.put("distributor_id", 269);
		merged.put("salesperson_id", 12);

		service.login(request, merged);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> credentialsCaptor = ArgumentCaptor.forClass(Map.class);
		verify(orchestrator).attempt(credentialsCaptor.capture());
		Map<String, Object> credentials = credentialsCaptor.getValue();
		assertEquals(269, credentials.get("distributor_id"));
		assertEquals(12, credentials.get("salesperson_id"));
	}
}