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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；page_template_detail（normalizePageTemplateDetail 恒 list/config 两键；空态 {list:[],config:[]}）。
 * 来源二分支：weapp_customize_page_id>0 → wechat 自定义页装修（version shop_N/v1.0.1）；否则 resolved_pages_template_id>0 → theme 模板装修（v1.0.2；tab_bar/tab_bar_lang 被 normalize 丢弃）。
 */
@Schema(name = "EmployeeStoreHomeTemplateDetail", description = "装修详情（恒 2 键；无内容 → 双空数组）")
public class EmployeeStoreHomeTemplateDetailDoc {

	@Schema(description = "装修组件行数组（6 键行；无内容 []）")
	public java.util.List<EmployeeStoreHomeComponentDoc> list;

	@Schema(description = "组件 params 中含 name+base 的深拷贝过滤副本数组（config；无内容 []）")
	public java.util.List<java.util.Map<String, Object>> config;
}
