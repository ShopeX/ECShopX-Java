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
 * 仅 OpenAPI 文档；审核话题请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；非 JSON CT：form/query 参数折叠（topic_id[]/topic_id[0] → 数组））。
 * status 必填非 0 整数（**无枚举白名单**，任意非 0 int 落库；小数/超 int/Boolean true/非数字串 → 422「status参数格式无效」；null/false/0/"0"/空白 → 422「status参数不能为空」）。
 * topic_id 必填（null/false/空白/0/空集合 → 422「topic_id参数不能为空」）；标量或数组；元素 Number longValue 截断（**负数/0 元素不拦截**）、字符串非数字/空白/null → 422「topic_id 格式无效」；**无去重**。
 * refuse_reason 可选：非 null → toString 落库 manual_refuse_reason；缺失/null → 空串（**通过审核也会覆盖清空拒绝原因**）。
 * **非法 JSON body 不产生真实 400**（required=false → null，落到 status 缺失 422）。
 */
@Schema(name = "WsugcTopicVerifyBody")
public class WsugcTopicVerifyBodyDoc {

	@Schema(description = "审核状态（非 0 整数；常用 1 审核通过 / 4 人工拒绝；无白名单校验）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object status;

	@Schema(description = "话题 id（标量或数组；本租户行数须等于 id 个数，否则 422 未查询到更新数据；无去重）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2]")
	public Object topic_id;

	@Schema(description = "人工拒绝原因（可选；缺失/null 落库空串，覆盖原值）", example = "内容不合规")
	public String refuse_reason;
}
