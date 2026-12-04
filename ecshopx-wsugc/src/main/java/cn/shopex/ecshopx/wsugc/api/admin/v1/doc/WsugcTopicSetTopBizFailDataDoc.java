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
 * 仅 OpenAPI 文档；话题置顶业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 * 三种文案：topic_id参数不能为空（缺失/null/空白串/空集合）；topic_id 参数格式错误（非可迭代标量类型/元素 ≤0/元素非字符串非数字）；未查询到更新数据（字符串元素非数字/本租户无匹配行）。
 */
@Schema(name = "WsugcTopicSetTopBizFailData")
public class WsugcTopicSetTopBizFailDataDoc {

	@Schema(description = "错误文案（三种固定）", example = "未查询到更新数据")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
