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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （data 固定 total_count + list 两键，见 {@code AftersalesAdminListService.getAftersalesList}）。
 */
@Schema(name = "AftersalesListSuccessEnvelope")
public class AftersalesListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果")
	public AftersalesListDataDoc data;

	@Schema(name = "AftersalesListData")
	public static class AftersalesListDataDoc {

		@Schema(description = "匹配总数（count SQL 结果；店铺权限交集为空时固定 0）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = AftersalesListRowDoc.class),
				arraySchema = @Schema(description = "售后列表（当前页，默认 create_time 倒序）；无匹配为 []"))
		public List<AftersalesListRowDoc> list;
	}
}