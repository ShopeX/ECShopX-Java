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
 * 仅 OpenAPI 文档；更新侧边栏参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。i18n 文案随请求语言（默认 zh-CN）。
 */
@Schema(name = "ThemeSideBarUpdateBizFailData")
public class ThemeSideBarUpdateBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ id 不能为空（路径空白）/ 名称不能为空 / 关联页面不能为空 / 关联页面数组元素须为字符串或整数 / 关联页面须为数组或字符串（以上 i18n）/ 未查询到更新数据（行不存在/跨公司，含非整数 id 绑定查询无行）/ {token列表}不可以重复配置（同公司+区域启用行 pages 冲突，排除自身）", example = "index不可以重复配置")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
