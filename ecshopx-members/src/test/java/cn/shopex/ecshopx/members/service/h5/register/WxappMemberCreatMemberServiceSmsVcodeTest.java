/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.members.service.h5.register;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.service.setting.WhitelistSettingRedisService;
import cn.shopex.ecshopx.members.mapper.MembersWhitelistMapper;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.members.service.reg.MemberRegSettingService;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappMemberCreatMemberServiceSmsVcodeTest {

	@Mock
	private MemberAccountService memberAccountService;

	@Mock
	private MemberRegSettingService memberRegSettingService;

	@Mock
	private MembersWhitelistMapper membersWhitelistMapper;

	@Mock
	private WhitelistSettingRedisService whitelistSettingRedisService;

	private WxappMemberCreatMemberService service;

	@BeforeEach
	void setUp() {
		service =
				new WxappMemberCreatMemberService(
						memberAccountService,
						memberRegSettingService,
						membersWhitelistMapper,
						whitelistSettingRedisService);
		when(whitelistSettingRedisService.getMergedConfig(anyLong(), any()))
				.thenReturn(Collections.emptyMap());
	}

	@Test
	void creatMember_local_whenSmsVcodeInvalid_throwsAndDoesNotCreate() {
		when(memberRegSettingService.checkSmsVcode(
						eq("15601636092"), eq(38L), eq("111111"), eq("sign")))
				.thenReturn(false);

		Map<String, Object> post = new LinkedHashMap<>();
		post.put("auth_type", "local");
		post.put("check_type", "sign");
		post.put("mobile", "15601636092");
		post.put("password", "111111");
		post.put("vcode", "111111");
		post.put("user_type", "local");
		post.put("company_id", 38L);

		ResourceException ex = assertThrows(ResourceException.class, () -> service.creatMember(post));
		assertEquals("短信验证码错误", ex.getMessage());
		verify(memberAccountService, never()).creatMemberForH5Post(anyMap(), anyBoolean());
	}
}
