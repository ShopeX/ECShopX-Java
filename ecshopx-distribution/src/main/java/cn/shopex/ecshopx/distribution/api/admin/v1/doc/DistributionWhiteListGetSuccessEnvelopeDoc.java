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
 * 仅 OpenAPI 文档；获取店铺白名单成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributorWhiteListController:237-239）。data 恒 2 键：list（按 mobile 分组行数组）、total_count（**字符串**，String.valueOf(total)）。
 * 只读查询，无副作用。本方法无 @Activated。
 */
@Schema(name = "DistributionWhiteListGetSuccessEnvelope")
public class DistributionWhiteListGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 list/total_count）")
	public DistributionWhiteListGetDataDoc data;

	@Schema(name = "DistributionWhiteListGetData")
	public static class DistributionWhiteListGetDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = DistributionWhiteListGetRowDoc.class),
				arraySchema = @Schema(description = "白名单行数组（按 mobile 分组，当前页）"))
		public List<DistributionWhiteListGetRowDoc> list;

		@Schema(description = "总条数（**字符串**，String.valueOf(分组总数)）", example = "1")
		public String total_count;
	}
}