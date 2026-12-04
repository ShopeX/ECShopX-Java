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


package cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；上传菜单业务/参数失败 data（HTTP 仍 200；DINGO_422 或控制器直接构造）。
 */
@Schema(name = "ShopmenuBorderUploadBizFailData")
public class ShopmenuBorderUploadBizFailDataDoc {

	@Schema(description = "错误文案：请上传菜单文件 / 菜单文件不是合法 JSON，无法解析为数组 / 菜单文件 JSON 根节点须为 JSON 数组 / 菜单数据须为 JSON 对象数组 / {name}菜单唯一标识不能为空 / menu_type 须为 JSON 字符串数组 / name_lang 须为 JSON 对象 / 导入失败（INSERT 影响非 1）/ 其他内部异常原文案（ResourceException 包装）",
			example = "菜单文件 JSON 根节点须为 JSON 数组")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
