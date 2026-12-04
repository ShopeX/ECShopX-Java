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
 * 仅 OpenAPI 文档；删除话题成功 data（恒 2 键）。
 * topic_id 回显形态：**集合输入 → token 数组（Long/trim 串）；标量输入 → 单个 token**；message 恒「删除成功」（他租户 id 跳过也成功）。
 */
@Schema(name = "WsugcTopicDeleteData")
public class WsugcTopicDeleteDataDoc {

	@Schema(description = "请求 topic_id 回显（集合 → 数组；标量 → 标量）", example = "[1,2]")
	public Object topic_id;

	@Schema(description = "结果文案，固定 删除成功", example = "删除成功")
	public String message;
}
