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
 * 仅 OpenAPI 文档；审核话题成功 data（恒 6 键，LinkedHashMap 顺序 topic_id → status → refuse_reason → manual_refuse_reason → manual_verify_time → message）。
 * 副作用（**无事务**）：单条 UPDATE 本租户 topic_id IN → status/manual_refuse_reason/manual_verify_time=now；**影响行数 < id 个数 → 422 未查询到更新数据（UPDATE 已生效不回滚；重复 id 也会触发）**；操作日志（失败忽略）。无积分/消息联动。
 */
@Schema(name = "WsugcTopicVerifyData")
public class WsugcTopicVerifyDataDoc {

	@Schema(description = "话题 id 回显（集合/数组输入 → 归一化 long 数组；标量 → 单个 long）", example = "[1,2]")
	public Object topic_id;

	@Schema(description = "status 原样回显（输入字符串则回显字符串）", example = "1")
	public Object status;

	@Schema(description = "refuse_reason 原样回显（键缺失 → null）", nullable = true, example = "内容不合规")
	public Object refuse_reason;

	@Schema(description = "落库人工拒绝原因（refuse_reason toString；缺失/null → 空串）", example = "内容不合规")
	public String manual_refuse_reason;

	@Schema(description = "落库人工审核时间（秒，本次操作时间）", example = "1767225600")
	public Long manual_verify_time;

	@Schema(description = "固定文案", example = "审核成功")
	public String message;
}
