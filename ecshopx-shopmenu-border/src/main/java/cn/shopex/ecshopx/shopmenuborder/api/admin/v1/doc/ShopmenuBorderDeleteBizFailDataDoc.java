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
 * 仅 OpenAPI 文档；删除平台菜单业务/参数失败 data（HTTP 仍 200；控制器 catch → {data:{message,status_code:422}}）。
 */
@Schema(name = "ShopmenuBorderDeleteBizFailData")
public class ShopmenuBorderDeleteBizFailDataDoc {

	@Schema(description = "错误文案：参数错误（路径 ID trim 后空白或 \"0\"）/ 当前菜单还有子菜单，不可删除（存在未禁用子菜单）",
			example = "当前菜单还有子菜单，不可删除")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
