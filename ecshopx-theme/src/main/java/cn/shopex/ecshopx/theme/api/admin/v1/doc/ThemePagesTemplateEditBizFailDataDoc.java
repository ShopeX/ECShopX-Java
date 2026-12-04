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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑模板业务/参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ThemePagesTemplateEditBizFailData")
public class ThemePagesTemplateEditBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ 请求体格式错误（body 非对象）/ regionauth_id 无效 / 缺少模板展示类型 / element_edit_status 格式错误 / template_content 结构错误：挂件同步需以 JSON 对象为根且包含 content 数组（根为非空数组）/ template_content 结构错误：缺少 content 数组 / template_content 结构错误：content 须为数组 / 挂件 id 与模板不匹配 / 装修配置格式无效 / 挂件配置格式错误 / 挂件保存失败 / template_content 序列化失败 / 标签不存在或不可用（meber_tags 校验）/ 未查询到更新数据",
			example = "挂件 id 与模板不匹配")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
