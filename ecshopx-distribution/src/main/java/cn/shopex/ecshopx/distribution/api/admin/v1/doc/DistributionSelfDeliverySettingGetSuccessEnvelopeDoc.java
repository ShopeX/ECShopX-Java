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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取商家自配送配置成功信封（**标准 ApiResult**，SelfDeliveryController:69-78）。
 * data 为 Redis {@code SelfDeliverySetting:{sha1(companyId)}:{suffix}} 解码 Map（保存态原样透传）；
 * 无键/空/字面 null → 默认结构（is_open=false、min_amount=0、freight_fee=0、rule 2 条 {selected=false,full=0,freight_fee=0}）；
 * 解析失败/解码 null → **data=null**（{code:200,msg:success,data:null}）。
 * 已证固定键证据：{@code SelfDeliverySettingReadService.defaultTemplate}；其余键为保存态透传。
 */
@Schema(name = "DistributionSelfDeliverySettingGetSuccessEnvelope")
public class DistributionSelfDeliverySettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "自配送配置（默认/保存态对象；解析失败 → null）")
	public DistributionSelfDeliverySettingDoc data;

	@Schema(name = "DistributionSelfDeliverySetting", description = "自配送配置（默认 4 键；保存态透传）")
	public static class DistributionSelfDeliverySettingDoc {

		@Schema(description = "是否开启自配送（缺省 false）", example = "false")
		public Boolean is_open;

		@Schema(description = "起送金额（缺省 0）", example = "0")
		public Integer min_amount;

		@Schema(description = "运费（缺省 0）", example = "0")
		public Integer freight_fee;

		@ArraySchema(
				schema = @Schema(implementation = DistributionSelfDeliveryRuleItemDoc.class),
				arraySchema = @Schema(description = "满减运费规则（默认 2 条）"))
		public List<DistributionSelfDeliveryRuleItemDoc> rule;
	}

	@Schema(name = "DistributionSelfDeliveryRuleItem")
	public static class DistributionSelfDeliveryRuleItemDoc {

		@Schema(description = "是否选中（缺省 false）", example = "false")
		public Boolean selected;

		@Schema(description = "满额（缺省 0）", example = "0")
		public Integer full;

		@Schema(description = "运费（缺省 0）", example = "0")
		public Integer freight_fee;
	}
}