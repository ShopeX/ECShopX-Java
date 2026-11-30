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
 * （data 固定 total_count + list + count 三键，total_count 与 count 同值）。
 */
@Schema(name = "AdapayDealerListSuccessEnvelope")
public class AdapayDealerListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果")
	public AdapayDealerListDataDoc data;

	@Schema(name = "AdapayDealerListData")
	public static class AdapayDealerListDataDoc {

		@Schema(description = "匹配总数（超 Integer.MAX_VALUE 截断；与 count 同值）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = AdapayDealerListRowDoc.class),
				arraySchema = @Schema(description = "经销商账号数组（当前页）；无匹配为 []"))
		public List<AdapayDealerListRowDoc> list;

		@Schema(description = "匹配总数（与 total_count 同值）", example = "1")
		public Integer count;
	}
}