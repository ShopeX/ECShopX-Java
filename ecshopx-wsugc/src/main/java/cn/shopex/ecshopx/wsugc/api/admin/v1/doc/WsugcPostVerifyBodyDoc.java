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
 * 仅 OpenAPI 文档；审核（笔记）请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；form：合并后 post_id/post_id[] 可解析 long 去重覆盖）。
 * status：必填非 null 非 0 整数（缺席/null/0 → 422「status参数不能为空」；小数/Boolean/非整数串 → 422「status参数格式无效」）。
 * post_id：必填（null/空集合 → 422「post_id参数不能为空」）；元素 null/空白/非整数 → 422「post_id 格式无效」（**全部须可解析，与评论审核的字符串保留不同**）。
 * **拒绝式租户守卫**：无行/行数不匹配/他租户 → 422「无权访问该笔记」。refuse_reason 可 null（落库空串）。
 * 副作用：UPDATE post.status/manual_refuse_reason/updated + **status=4 逐篇扣积分 9920（reduce）+ 发站内拒绝消息（refusePost）；status=1 逐篇加积分 20**（积分/消息失败均忽略）。
 */
@Schema(name = "WsugcPostVerifyBody")
public class WsugcPostVerifyBodyDoc {

	@Schema(description = "审核状态（必填非 0 整数；1 通过加分/4 人工拒绝扣分+消息）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object status;

	@Schema(description = "笔记 id（标量或数组；元素全部须可解析整数）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[10,11]")
	public Object post_id;

	@Schema(description = "拒绝原因（可 null；status=4 时作为站内消息内容）", example = "包含违规内容")
	public Object refuse_reason;

	@Schema(description = "操作人 id 兜底（仅 local profile 且 JWT operator_id 为 0 时生效）", example = "1001")
	public Object user_id;
}
