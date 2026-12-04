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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；审核评论请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；form：合并后 comment_id/comment_id[] 原始非空串去重覆盖）。
 * status：必填非 null 且非 0（否则 422「status参数不能为空」）；整数（小数/Boolean/非整数串 → 422「status参数格式无效」）。
 * comment_id：必填（null/空集合 → 422「comment_id参数不能为空」）；元素 null/Boolean/空白 → 422「comment_id 格式无效」；可解析整数 → Long，否则字符串保留参与 IN 并回显。
 * refuse_reason：可 null（落库空串）；status=4 时逐条给本租户评论作者发站内拒绝消息（失败忽略）。
 * JWT company_id ≤0/缺失 → 422「无相关企业信息！」；operator_id 缺省 0（local profile 可用 body.user_id 兜底）；username 缺省「系统管理员」。
 */
@Schema(name = "WsugcCommentVerifyBody")
public class WsugcCommentVerifyBodyDoc {

	@Schema(description = "审核状态（必填非 0 整数；1 通过/4 人工拒绝等）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object status;

	@Schema(description = "评论 id（标量或数组；元素须非空非 Boolean）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[101,102]")
	public Object comment_id;

	@Schema(description = "拒绝原因（可 null；status=4 时作为站内消息内容）", example = "包含违规内容")
	public Object refuse_reason;

	@Schema(description = "操作人 id 兜底（仅 local profile 且 JWT operator_id 为 0 时生效）", example = "1001")
	public Object user_id;
}
