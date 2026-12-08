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
 * 仅 OpenAPI 文档；创建话题成功信封（**标准 ApiResult**，wsugc front
 * TopicController.createTopic → FrontUgcTopicCreateService.createForMember）。
 *
 * <p>data 恒 **17 键**（16 输出列 + message，键按字母序）：**不含 mobile**。
 *
 * <p>**operator_id 恒 null**（DB 仍写 0）；ai_verify_time / manual_verify_time /
 * ai_refuse_reason / manual_refuse_reason **恒 null**（新建不写审核时间与拒绝原因）；
 * **is_top 恒 0、p_order 恒 0、source 恒 1、enabled 恒 1**；user_id 输出 int；
 * created 与 updated 同为本次 Unix 秒。
 *
 * <p>status 由微信文本安全检测决定：pass→1、risky→4、其它（含关闭检测/取 token 失败/异常）→0；
 * message 随 status：1→「创建成功」、4→「话题违规，审核失败，请修改后重新提交」、
 * 0 及其它→「话题已提交，人工审核中」。
 *
 * <p>副作用：INSERT wsugc_topic；调用微信内容安全接口（含 access_token 获取）。
 */
@Schema(
		name = "WsugcFrontTopicCreateSuccessEnvelope",
		description = "创建话题成功信封（标准 ApiResult；data 恒 17 键，无 mobile）")
public class WsugcFrontTopicCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建话题（恒 17 键）")
	public WsugcFrontTopicCreateDataDoc data;

	@Schema(name = "WsugcFrontTopicCreateData", description = "新建话题（16 输出列 + message；键按字母序）")
	public static class WsugcFrontTopicCreateDataDoc {

		@Schema(description = "机器拒绝原因（**新建恒 null**）", nullable = true)
		public String ai_refuse_reason;

		@Schema(description = "机器审核时间（**新建恒 null**，不转字符串）", nullable = true)
		public Long ai_verify_time;

		@Schema(description = "公司 ID（取 claims.company_id，缺省 1；**不受入参 company_id 影响**）", example = "38")
		public Long company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "是否启用（**恒 1**）", example = "1")
		public Integer enabled;

		@Schema(description = "是否置顶（**恒 0**）", example = "0")
		public Integer is_top;

		@Schema(description = "人工拒绝原因（**新建恒 null**）", nullable = true)
		public String manual_refuse_reason;

		@Schema(description = "人工审核时间（**新建恒 null**）", nullable = true)
		public Long manual_verify_time;

		@Schema(
				description = "结果文案（status=1 创建成功 / status=4 违规 / 其它 人工审核中）",
				example = "创建成功",
				allowableValues = {"创建成功", "话题违规，审核失败，请修改后重新提交", "话题已提交，人工审核中"})
		public String message;

		@Schema(description = "经手管理员 ID（**响应恒 null**，DB 仍写 0）", nullable = true)
		public Long operator_id;

		@Schema(description = "排序值（**恒 0**）", example = "0")
		public Integer p_order;

		@Schema(description = "来源（**恒 1**，1 用户 / 2 官方）", example = "1")
		public Integer source;

		@Schema(
				description = "审核状态（微信文本检测：pass→1、risky→4、其它→0）",
				example = "1",
				allowableValues = {"0", "1", "4"})
		public Integer status;

		@Schema(description = "话题 ID（自增回填）", example = "7")
		public Long topic_id;

		@Schema(description = "话题名称（trim 后入库值）", example = "夏日穿搭")
		public String topic_name;

		@Schema(description = "更新时间（Unix 秒，与 created 同值）", example = "1765123200")
		public Integer updated;

		@Schema(description = "创建人会员 ID（**输出 int**；null → 0）", example = "102")
		public Integer user_id;
	}
}