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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长申请信息成功信封，对应
 * {@code CommunityChiefApplyInfoQueryService.getApplyInfoForAdmin}：
 * data=申请对象 9 键；**apply_id 非数字或查无时 data 为空数组 []**（见控制器注解 success-empty 示例）。
 */
@Schema(name = "CommunityChiefApplyInfoSuccessEnvelope")
public class CommunityChiefApplyInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "团长申请对象（9 键；非数字 id/查无时整个 data 为 []）")
	public CommunityChiefApplyInfoDataDoc data;

	@Schema(name = "CommunityChiefApplyInfoData")
	public static class CommunityChiefApplyInfoDataDoc {

		@Schema(description = "申请 id", example = "1")
		public Long apply_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "店铺 id（0 表示平台团长申请；nullable）", nullable = true, example = "0")
		public Integer distributor_id;

		@Schema(description = "会员 id", nullable = true, example = "5")
		public Long user_id;

		@Schema(description = "团长名称", nullable = true, example = "张三")
		public String chief_name;

		@Schema(description = "团长手机号（明文输出，无 DataPass 遮罩）", nullable = true, example = "13800138000")
		public String chief_mobile;

		@Schema(
				description =
						"附加信息（库 JSON 解析回任意 JSON 值：动态字段键值对象；空/解析失败 null；"
								+ "**空对象 {} 归一为 []**（对齐 PHP json_decode 行为）；键名由申请时动态字段决定）",
				nullable = true,
				example = "{\"紧急联系人\":\"李四\"}")
		public Object extra_data;

		@Schema(description = "审批状态：0 未审批 / 1 同意 / 2 驳回", example = "0")
		public Integer approve_status;

		@Schema(description = "拒绝原因（未驳回 null）", nullable = true)
		public String refuse_reason;
	}
}