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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数值属性详情成功信封（标准 ApiResult，ServiceLabelsController.getServiceLabelsDetail）。
 * 证据：{@code ServiceLabelsCreateService.getServiceLabelsDetail} → toDetailResponseMap 恒 8 键
 * label_id/label_name/label_price/label_desc/service_type/company_id/created/updated（service_labels 行）。只读，无写库。
 */
@Schema(name = "ServiceLabelsDetailSuccessEnvelope")
public class ServiceLabelsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "数值属性行（恒 8 键）")
	public ServiceLabelsDetailDataDoc data;

	@Schema(name = "ServiceLabelsDetailData")
	public static class ServiceLabelsDetailDataDoc {

		@Schema(description = "数值属性 ID", example = "1")
		public Long label_id;

		@Schema(description = "属性名称", example = "次卡次数")
		public String label_name;

		@Schema(description = "属性价格（单位分）", example = "10000")
		public Integer label_price;

		@Schema(description = "属性描述", example = "")
		public String label_desc;

		@Schema(description = "服务类型（point 积分 / deposit 储值 / timescard 次卡）", example = "timescard")
		public String service_type;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;
	}
}