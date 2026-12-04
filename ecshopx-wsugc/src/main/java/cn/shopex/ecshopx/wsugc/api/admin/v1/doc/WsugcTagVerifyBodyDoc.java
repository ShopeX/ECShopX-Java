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
 * 仅 OpenAPI 文档；审核标签请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；form：合并后 tag_id/tag_id[] 可解析 long 去重覆盖）。
 * status：必填非 null 非 0 整数（缺席/null/0 → 422「status参数不能为空」；小数/Boolean/非整数串 → 422「status参数格式无效」）。
 * tag_id：必填（null/空集合 → 422「tag_id参数不能为空」）；元素全部须可解析整数（否则 422「tag_id 格式无效」）。
 * **拒绝式租户守卫**：无行/行数不匹配/他租户 → 422「无权访问该标签」。refuse_reason 可 null（落库空串）。
 * 副作用：UPDATE tag.status/manual_refuse_reason/**manual_verify_time=当前秒** + 操作日志（失败忽略）；无积分/消息联动。
 */
@Schema(name = "WsugcTagVerifyBody")
public class WsugcTagVerifyBodyDoc {

	@Schema(description = "审核状态（必填非 0 整数）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object status;

	@Schema(description = "标签 id（标量或数组；元素全部须可解析整数）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2]")
	public Object tag_id;

	@Schema(description = "拒绝原因（可 null；落库空串）", example = "包含违规内容")
	public Object refuse_reason;
}
