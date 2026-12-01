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
 * 仅 OpenAPI 文档；更新数值属性成功信封（标准 ApiResult，ServiceLabelsController.updateServiceLabels）。
 * 证据：{@code ServiceLabelsCreateService.updateServiceLabels} 返回 toDetailResponseMap 恒 8 键
 * label_id/label_name/label_price（分）/label_desc/service_type/company_id/created/updated（更新后行）。
 * 副作用（事务）：UPDATE service_labels（label_name/label_price/label_desc/service_type/updated）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "ServiceLabelsUpdateSuccessEnvelope")
public class ServiceLabelsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后的数值属性行（恒 8 键）")
	public ServiceLabelsUpdateDataDoc data;

	@Schema(name = "ServiceLabelsUpdateData")
	public static class ServiceLabelsUpdateDataDoc {

		@Schema(description = "数值属性 ID（路径值）", example = "1")
		public Long label_id;

		@Schema(description = "属性名称（trim 后）", example = "次卡次数")
		public String label_name;

		@Schema(description = "属性价格（单位分，元值 ×100 HALF_UP）", example = "10000")
		public Integer label_price;

		@Schema(description = "属性描述（缺省/null → \"\"）", example = "")
		public String label_desc;

		@Schema(description = "服务类型（point/deposit/timescard）", example = "timescard")
		public String service_type;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，本次更新刷新）", example = "1700000000")
		public Integer updated;
	}
}