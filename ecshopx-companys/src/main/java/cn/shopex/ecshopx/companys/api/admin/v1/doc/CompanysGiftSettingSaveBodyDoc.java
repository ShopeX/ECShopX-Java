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
 * 仅 OpenAPI 文档；赠品相关设置保存请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.setGiftSetting}（query 首个非空白值 + body 覆盖）→
 * {@code GiftSettingRedisService.saveGiftSetting}（仅读 2 键，布尔 true 或字符串 "true"（区分大小写）判 true，
 * 其余含缺失一律 false；整键覆盖写入）。
 */
@Schema(
		name = "CompanysGiftSettingSaveBody",
		description =
				"赠品设置保存请求体（仅 2 键；布尔 true 或字符串 \"true\"（区分大小写，query 形态可生效）才开启；"
						+ "缺失/其他值一律存 false——**未传键会被重置为 false**）")
public class CompanysGiftSettingSaveBodyDoc {

	@Schema(
			description = "下单扣减门店赠品库存（可选；true/\"true\" 开启；缺失/null/1/\"1\"/\"TRUE\" 均存 false）",
			example = "true")
	public Object minus_shop_gift_store;

	@Schema(
			description = "校验赠品库存（可选；同 minus_shop_gift_store 判定规则）",
			example = "true")
	public Object check_gift_store;
}