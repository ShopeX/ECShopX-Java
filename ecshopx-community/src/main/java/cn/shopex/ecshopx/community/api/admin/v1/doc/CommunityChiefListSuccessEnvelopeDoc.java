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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；团长列表成功信封，对应 {@code CommunityChiefService.listChiefsByDistributorJoin}：
 * data={total_count,list:[CommunityChiefListRowDto 27 键]}；created_at 倒序；
 * 行经 Jackson SnakeCase 序列化（null 键保留）。
 */
@Schema(name = "CommunityChiefListSuccessEnvelope")
public class CommunityChiefListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CommunityChiefListDataDoc data;

	@Schema(name = "CommunityChiefListData")
	public static class CommunityChiefListDataDoc {

		@Schema(description = "匹配总数（全量计数，不受分页影响）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = CommunityChiefRowDoc.class),
				arraySchema = @Schema(description = "团长行（27 键；created_at 倒序；无匹配为 []）"))
		public List<CommunityChiefRowDoc> list;
	}
}