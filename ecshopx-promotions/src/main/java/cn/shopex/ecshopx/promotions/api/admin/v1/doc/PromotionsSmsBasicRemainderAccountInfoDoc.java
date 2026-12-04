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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；Prism sms.newinfo 响应 info.account_info（账户信息）。
 * 键集证据：ecshopx-api Sms.php @SWG（同源透传）+ 用户确认样例；Prism 后续新增键运行时仍透传。
 */
@Schema(name = "PromotionsSmsBasicRemainderAccountInfo")
public class PromotionsSmsBasicRemainderAccountInfoDoc {

	@Schema(description = "绑定手机号（可空串）", example = "")
	public String mobile;

	@Schema(description = "账户状态（字符串，1=激活）", example = "1")
	public String active;

	@Schema(description = "Prism 企业账户 entid", example = "8813091119380")
	public String entid;

	@Schema(description = "业务用户 ID（可空串）", example = "")
	public String biz_user_id;
}
