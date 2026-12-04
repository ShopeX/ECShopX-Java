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
 * 仅 OpenAPI 文档；绑定分类请求体（@FlexibleBody(required=false) Map；body containsKey 优先，否则 query/表单参数）。
 * category_id：必填非空白（422「分类ID不能为空」）；Long 解析（非整数 → 422「category_id 格式不正确」）。
 * regionauth_id：可选（空白/null → 0；非整数 → 422「regionauth_id 格式不正确」）。未知键忽略。
 * 校验链：页面（id+company+regionauth）不存在 →「页面不存在」；page_type≠category →「只能绑定分类页」；分类不存在 →「分类不存在」；
 * 层级/主类目校验 →「只能绑定一级管理分类」或「只能绑定一级销售分类」（随产品模型）。
 * 副作用：占用分类先清 customize_page_id（含 JWT distributor_id 条件）再 UPDATE items_category 绑定。
 */
@Schema(name = "WechatCustomizePageBindCategoryBody")
public class WechatCustomizePageBindCategoryBodyDoc {

	@Schema(description = "分类ID（必填非空白；Long）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
	public Object category_id;

	@Schema(description = "区域ID（可选；空白/null → 0；Long）", example = "0")
	public Object regionauth_id;
}
