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
 * 仅 OpenAPI 文档；团长申请列表成功信封，对应
 * {@code CommunityChiefApplyInfoQueryService.listApplyForAdmin}：
 * data={total_count,list:[行 6 键]}；created_at 倒序；无匹配 {total_count:0,list:[]}。
 */
@Schema(name = "CommunityChiefApplyListSuccessEnvelope")
public class CommunityChiefApplyListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CommunityChiefApplyListDataDoc data;

	@Schema(name = "CommunityChiefApplyListData")
	public static class CommunityChiefApplyListDataDoc {

		@Schema(description = "匹配总数（全量计数，不受分页影响）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = CommunityChiefApplyListRowDoc.class),
				arraySchema = @Schema(description = "团长申请行（6 键；created_at 倒序；无匹配为 []）"))
		public List<CommunityChiefApplyListRowDoc> list;
	}

	@Schema(name = "CommunityChiefApplyListRow", description = "团长申请列表行（6 键）")
	public static class CommunityChiefApplyListRowDoc {

		@Schema(description = "申请 id", example = "1")
		public Long apply_id;

		@Schema(description = "会员 id", nullable = true, example = "5")
		public Long user_id;

		@Schema(description = "团长名称", nullable = true, example = "张三")
		public String chief_name;

		@Schema(description = "团长手机号（明文输出，无 DataPass 遮罩）", nullable = true, example = "13800138000")
		public String chief_mobile;

		@Schema(description = "审批状态：0 未审批 / 1 同意 / 2 驳回", example = "0")
		public Integer approve_status;

		@Schema(description = "申请创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created_at;
	}
}