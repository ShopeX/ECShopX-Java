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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；赠品相关设置查询成功信封，对应
 * {@code ApiResult.ok(GiftSettingRedisService.getGiftSetting(companyId))}：
 * Redis giftSetting:{companyId} Map 透传，minus_shop_gift_store/check_gift_store 缺失/null 补 false；
 * 无值/解析异常/任何读取异常均返回 {两键:false}（**异常静默，不报错**）。
 */
@Schema(name = "CompanysGiftSettingGetSuccessEnvelope")
public class CompanysGiftSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "赠品设置（两键恒有；正常存储仅此两键）")
	public CompanysGiftSettingGetDataDoc data;

	@Schema(name = "CompanysGiftSettingGetData")
	public static class CompanysGiftSettingGetDataDoc {

		@Schema(
				description = "下单扣减门店赠品库存（恒有；缺失/null/异常缺省 false；保存侧布尔 true 或字符串 \"true\"（区分大小写）判 true）",
				example = "false")
		public Boolean minus_shop_gift_store;

		@Schema(
				description = "校验赠品库存（恒有；同上规则；开启后下单侧按可用库存钳制赠品数量）",
				example = "false")
		public Boolean check_gift_store;
	}
}