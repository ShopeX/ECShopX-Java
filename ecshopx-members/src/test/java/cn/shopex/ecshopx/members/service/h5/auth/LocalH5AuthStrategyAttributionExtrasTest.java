package cn.shopex.ecshopx.members.service.h5.auth;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.members.config.H5LocalProperties;
import cn.shopex.ecshopx.members.domain.Members;
import cn.shopex.ecshopx.members.mapper.MembersMapper;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.members.service.email.MemberEmailVerificationService;
import cn.shopex.ecshopx.members.service.reg.MemberRegSettingService;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LocalH5AuthStrategyAttributionExtrasTest {

	@Mock
	private MemberAccountService memberAccountService;

	@Mock
	private MemberRegSettingService memberRegSettingService;

	@Mock
	private MemberEmailVerificationService memberEmailVerificationService;

	@Mock
	private MembersMapper membersMapper;

	private H5LocalProperties h5LocalProperties;

	private LocalH5AuthStrategy strategy;

	@BeforeEach
	void setUp() {
		h5LocalProperties = new H5LocalProperties();
		h5LocalProperties.setSystemIsSaas(true);
		h5LocalProperties.setSystemMainCompanysId("");
		strategy = new LocalH5AuthStrategy(
				h5LocalProperties,
				memberAccountService,
				memberRegSettingService,
				memberEmailVerificationService,
				membersMapper);
	}

	@Test
	void resolve_autoRegister_passesDistributorAndSalespersonExtras() {
		when(memberAccountService.findMemberByCompanyAndMobile(eq(38L), eq("18516371552")))
				.thenReturn(null);

		Map<String, Object> created = new LinkedHashMap<>();
		created.put("user_id", 1L);
		created.put("company_id", 38L);
		created.put("is_new", 1);
		when(memberAccountService.createMemberLocalAutoRegister(
						eq(38L), eq("18516371552"), eq("012706"), anyMap()))
				.thenReturn(created);

		Map<String, Object> tokenData = new LinkedHashMap<>();
		tokenData.put("user_id", 1L);
		tokenData.put("company_id", 38L);
		when(memberAccountService.getTokenData(any())).thenReturn(tokenData);

		Map<String, Object> credentials = new LinkedHashMap<>();
		credentials.put("company_id", 38L);
		credentials.put("check_type", "password");
		credentials.put("username", "18516371552");
		credentials.put("password", "012706");
		credentials.put("auto_register", 1);
		credentials.put("distributor_id", 269);
		credentials.put("salesperson_id", 12);

		strategy.resolve(credentials);

		verify(memberAccountService)
				.createMemberLocalAutoRegister(
						eq(38L),
						eq("18516371552"),
						eq("012706"),
						argThat(
								extras ->
										(Objects.equals(extras.get("distributor_id"), 269)
														|| Objects.equals(
																String.valueOf(extras.get("distributor_id")),
																"269"))
												&& (Objects.equals(extras.get("salesperson_id"), 12)
														|| Objects.equals(
																String.valueOf(extras.get("salesperson_id")),
																"12"))));
	}

	@Test
	void resolve_existingMember_doesNotCreate() {
		Members existing = mock(Members.class);
		when(existing.getUserId()).thenReturn(99L);
		when(existing.getPassword()).thenReturn("hashed");
		when(memberAccountService.findMemberByCompanyAndMobile(eq(38L), eq("18516371552")))
				.thenReturn(existing);
		when(memberAccountService.passwordMatches(eq("012706"), eq("hashed"))).thenReturn(true);

		Map<String, Object> tokenData = new LinkedHashMap<>();
		tokenData.put("user_id", 99L);
		tokenData.put("company_id", 38L);
		when(memberAccountService.getTokenData(any())).thenReturn(tokenData);

		Map<String, Object> credentials = new LinkedHashMap<>();
		credentials.put("company_id", 38L);
		credentials.put("check_type", "password");
		credentials.put("username", "18516371552");
		credentials.put("password", "012706");
		credentials.put("auto_register", 1);
		credentials.put("distributor_id", 269);
		credentials.put("salesperson_id", 12);

		strategy.resolve(credentials);

		verify(memberAccountService, never())
				.createMemberLocalAutoRegister(anyLong(), anyString(), anyString(), anyMap());
		verify(memberAccountService, never())
				.createMemberLocalAutoRegister(anyLong(), anyString(), anyString());
	}
}