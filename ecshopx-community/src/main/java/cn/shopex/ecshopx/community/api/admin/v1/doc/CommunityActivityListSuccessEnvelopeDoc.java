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
 * 仅 OpenAPI 文档；活动列表成功信封，对应 {@code CommunityActivityService.getActivityList}：
 * data={total_count,list:[行 33+条件键=34]}；activity_id 倒序；无匹配 {total_count:0,list:[]}。
 */
@Schema(name = "CommunityActivityListSuccessEnvelope")
public class CommunityActivityListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CommunityActivityListDataDoc data;

	@Schema(name = "CommunityActivityListData")
	public static class CommunityActivityListDataDoc {

		@Schema(description = "匹配总数（全量计数，不受分页影响）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = CommunityActivityListRowDoc.class),
				arraySchema = @Schema(description = "活动行（33 键 + 条件 activity_process = 34；activity_id 倒序；无匹配 []）"))
		public List<CommunityActivityListRowDoc> list;
	}
}