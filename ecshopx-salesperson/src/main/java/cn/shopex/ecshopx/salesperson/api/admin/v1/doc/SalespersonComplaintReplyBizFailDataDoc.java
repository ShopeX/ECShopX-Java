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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；回复导购员客诉业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SalespersonComplaintReplyBizFailData")
public class SalespersonComplaintReplyBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：回复内容不能超过255个字符（codePoint 计数）/ 未知的回复对象（reply_id 空白）/"
			+ " 请输入回复内容（reply_content 空白）/ 未查询到更新数据（reply_id 非整数/超 int 范围/查无/UPDATE 0 行/重查消失）/"
			+ " 客诉历史回复格式异常（旧 reply_content 非法 JSON 或序列化失败）",
			example = "请输入回复内容")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
