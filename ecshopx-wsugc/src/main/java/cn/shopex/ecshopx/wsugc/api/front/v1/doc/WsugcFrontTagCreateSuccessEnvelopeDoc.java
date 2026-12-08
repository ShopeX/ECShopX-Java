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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建图片标签成功信封（**标准 ApiResult**，wsugc front
 * TagController.createTag → FrontUgcTagCreateService.createForMember）。
 *
 * <p>data 恒 **16 键**（键按字母序）：**不返回 mobile**；**source 与 operator_id 恒 null**
 * （DB 实体仍写 1/0）；user_id 输出为 **int**；status 由微信文本安全检测决定。
 *
 * <p>message 三态：status=1「创建成功」、4「标签违规，审核失败，请修改后重新提交」、
 * 其它「标签已提交，人工审核中」。
 *
 * <p>**副作用**：INSERT tag；调用微信文本安全检测接口。
 */
@Schema(
		name = "WsugcFrontTagCreateSuccessEnvelope",
		description = "创建图片标签成功信封（标准 ApiResult；data 恒 16 键）")
public class WsugcFrontTagCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "标签行与结果文案（16 键）")
	public WsugcFrontTagCreateDataDoc data;

	@Schema(name = "WsugcFrontTagCreateData", description = "标签行（16 键，键按字母序）")
	public static class WsugcFrontTagCreateDataDoc {

		@Schema(description = "机器拒绝原因（新建为 null）", example = "", nullable = true)
		public String ai_refuse_reason;

		@Schema(description = "机器审核时间（新建为 null）", example = "0", nullable = true)
		public Long ai_verify_time;

		@Schema(description = "公司 ID（claims 值，缺省 1）", example = "38")
		public Long company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "是否启用（新建恒 1）", example = "1")
		public Integer enabled;

		@Schema(description = "人工拒绝原因（新建为 null）", example = "", nullable = true)
		public String manual_refuse_reason;

		@Schema(description = "人工审核时间（新建为 null）", example = "0", nullable = true)
		public Long manual_verify_time;

		@Schema(
				description = "结果文案（status=1 创建成功 / 4 标签违规… / 其它 标签已提交，人工审核中）",
				example = "创建成功",
				allowableValues = {"创建成功", "标签违规，审核失败，请修改后重新提交", "标签已提交，人工审核中"})
		public String message;

		@Schema(description = "经手人 ID（**响应恒 null**，DB 写 0）", nullable = true, example = "")
		public Object operator_id;

		@Schema(description = "排序（新建恒 0）", example = "0")
		public Integer p_order;

		@Schema(description = "来源（**响应恒 null**，DB 写 1）", nullable = true, example = "")
		public Object source;

		@Schema(
				description = "审核状态（微信文本检测：pass→1 / risky→4 / 其它→0）",
				example = "1",
				allowableValues = {"0", "1", "4"})
		public Integer status;

		@Schema(description = "标签 ID", example = "5")
		public Long tag_id;

		@Schema(description = "标签名称（trim 后）", example = "穿搭")
		public String tag_name;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(description = "创建人会员 ID（**输出为 int**；null → 0）", example = "102")
		public Integer user_id;
	}
}
