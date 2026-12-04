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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；绑定分类参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "WechatCustomizePageBindCategoryBizFailData")
public class WechatCustomizePageBindCategoryBizFailDataDoc {

	@Schema(description = "错误文案：页面不存在（路径 id 空白/非整数，或 id+company+regionauth 无行）/ regionauth_id 格式不正确 / 分类ID不能为空 / category_id 格式不正确 / 登录上下文无效 / 只能绑定分类页 / 分类不存在 / 只能绑定一级管理分类 / 只能绑定一级销售分类", example = "只能绑定分类页")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
