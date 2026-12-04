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
 * 仅 OpenAPI 文档；设置短信签名成功信封（标准 ApiResult，SmsSignSaveService.saveSmsSign）。data 恒 1 键 status（Boolean true）。
 * 副作用：查 sms_idiograph（company_id + shopex_uid 精确/IS NULL）——已有行 → **Prism /addcontent/updatebytoken** + UPDATE idiograph/updated
 * （0 行 → 422「记录不存在」）；无行 → **Prism /addcontent/newbytoken** + INSERT；Prism 会话令牌校验/刷新（可能回写 Redis）。
 * **OEM 数云（ecshopx.request-field.oem-shuyun 为真）不建 Prism client：更新分支 NPE、新建分支 insert(null) 异常 → 真实 500（实现缺口，如实记录）**。
 * **无 @Transactional**：Prism 成功后本地写失败不回滚远端。POST 触发 @ShopLog。@Activated(routeAlias="Promotions.sms.sign.save")。
 */
@Schema(name = "PromotionsSmsSignSaveSuccessEnvelope")
public class PromotionsSmsSignSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsSmsSignSaveDataDoc data;

	@Schema(name = "PromotionsSmsSignSaveData")
	public static class PromotionsSmsSignSaveDataDoc {

		@Schema(description = "保存成功，恒 true", example = "true")
		public Boolean status;
	}
}
