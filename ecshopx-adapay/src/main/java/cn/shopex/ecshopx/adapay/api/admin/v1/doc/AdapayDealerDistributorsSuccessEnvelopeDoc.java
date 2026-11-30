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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （data 固定 list + count 两键，无分页 pager）。
 */
@Schema(name = "AdapayDealerDistributorsSuccessEnvelope")
public class AdapayDealerDistributorsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果")
	public AdapayDealerDistributorsDataDoc data;

	@Schema(name = "AdapayDealerDistributorsData")
	public static class AdapayDealerDistributorsDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = AdapayDealerDistributorRowDoc.class),
				arraySchema = @Schema(description = "店铺数组（page_size>0 时当前页；≤0 时全量）；无匹配为 []"))
		public List<AdapayDealerDistributorRowDoc> list;

		@Schema(description = "匹配总数（超 Integer.MAX_VALUE 截断）", example = "1")
		public Integer count;
	}
}