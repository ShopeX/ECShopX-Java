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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 更新手机成功信封（标准 ApiResult，front MembersController.updateMemberMobile）。
 * 证据：{@code WxappMemberMobileChangeService.updateMemberMobile}——更新后重读 members →
 * data=mapMembersTable 29 键（复用 MembersFrontMemberCreateResult），**mobile 覆写为明文新号**。
 * 副作用：members.mobile（固定加密）/region_mobile/mobile_country_code/updated 更新；
 * member_operate_log 插入（operate_type=mobile，新旧号 JSON，operater=用户在云店自行修改）；
 * Redis 30 天冷却键写入（members.update-mobile.ttl-seconds 缺省 2592000）。
 */
@Schema(name = "MembersFrontMobileUpdateSuccessEnvelope")
public class MembersFrontMobileUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后会员行（mapMembersTable 29 键；mobile 覆写明文新号）")
	public MembersFrontMemberCreateResultDoc data;
}
