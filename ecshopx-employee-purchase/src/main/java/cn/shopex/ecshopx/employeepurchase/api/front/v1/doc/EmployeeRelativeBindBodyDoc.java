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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；亲友绑定 JSON 请求体（@FlexibleBody required=false Map，唯一读取键 invite_code）。证据：EmployeeController.bindRelative + EmployeeRelativeBindService.executeBindWithInviteLock。company_id/user_id/member_mobile 服务端自 claims 覆写。
 */
@Schema(name = "EmployeeRelativeBindBody")
public class EmployeeRelativeBindBodyDoc {

	@Schema(description = "邀请码（必填；invitecode 端点生成的 7 位数字；Redis ticket 解码企业/活动/邀请人）", example = "1234567")
	public String invite_code;
}
