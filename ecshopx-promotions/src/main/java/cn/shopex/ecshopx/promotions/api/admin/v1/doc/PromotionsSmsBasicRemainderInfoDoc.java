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
 * 仅 OpenAPI 文档；Prism sms.newinfo 响应 info（余额信息）。
 * 键集证据：ecshopx-api Sms.php @SWG + shopex_sms.vue 读取 sms_remainder.info.all_residual + 用户确认样例。
 */
@Schema(name = "PromotionsSmsBasicRemainderInfo")
public class PromotionsSmsBasicRemainderInfoDoc {

	@Schema(description = "账户信息")
	public PromotionsSmsBasicRemainderAccountInfoDoc account_info;

	@Schema(description = "附加消息（可空串）", example = "")
	public String msg;

	@Schema(description = "每月短信余额（字符串数字）", example = "435")
	public String month_residual;

	@Schema(description = "全部短信余额（字符串数字；管理端剩余条数取此键）", example = "435")
	public String all_residual;
}
