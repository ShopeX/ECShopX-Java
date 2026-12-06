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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 商户基础设置成功信封（标准 ApiResult，front MerchantController.getBaseSetting）。
 * 证据：控制器从 {@code MerchantBaseSettingQueryService.getBaseSetting} 全量配置中**仅取 3 键子集**：
 * display_on_pc（String，null → "false"）、settled_type（List&lt;String&gt;，元素 String.valueOf 归一，非 List → []）、
 * content（String，null → ""）。默认值同源 MerchantBaseSettingSaveService（"false"/[]/""）。
 * 只读（Redis/DB 配置 + 域名信息），无副作用；无业务失败分支。
 */
@Schema(name = "MerchantFrontBaseSettingSuccessEnvelope")
public class MerchantFrontBaseSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "基础设置子集（恒 3 键）")
	public MerchantFrontBaseSettingDataDoc data;

	@Schema(name = "MerchantFrontBaseSettingData")
	public static class MerchantFrontBaseSettingDataDoc {

		@Schema(description = "PC 端展示开关（String；缺省 \"false\"）", example = "false")
		public String display_on_pc;

		@Schema(description = "入驻类型集（String 数组；缺省 []）", example = "[\"personal\",\"enterprise\"]")
		public List<String> settled_type;

		@Schema(description = "入驻协议内容（String HTML；缺省 \"\"）", example = "")
		public String content;
	}
}
