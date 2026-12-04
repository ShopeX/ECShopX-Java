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
 * 仅 OpenAPI 文档；审核评论参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 */
@Schema(name = "WsugcCommentVerifyBizFailData")
public class WsugcCommentVerifyBizFailDataDoc {

	@Schema(description = "错误文案：无相关企业信息！（JWT company_id 缺失/非数字/≤0）/ status参数不能为空（缺席/null/0）/ status参数格式无效（小数/Boolean/非整数串）/ comment_id参数不能为空（null/空集合）/ comment_id 格式无效（元素 null/Boolean/空白）", example = "status参数不能为空")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
