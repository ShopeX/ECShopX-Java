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
 * 仅 OpenAPI 文档；页面配置行（恒 6 键：id/template_name/company_id/name/page_name(空白→index)/params）。
 * params：旧序列化格式解码 Map（语言译文命中优先；非 Map → 422「装修配置格式无效」）+ user_id=0/distributor_id=0 恒写 + e_activity_id 缺失补 0 + 首行 is_open 缺失补 true；
 * goodsScroll/goodsGrid（data 非空 List）/goodsGridTab（list 为 Map/List）触发商品价格回填（oemShuyun 时商户状态 null）。
 * **空结果 → 合成单行仅 {params:{is_open:true}}（1 键）**。
 */
@Schema(name = "WechatWxaPageParamsRow")
public class WechatWxaPageParamsRowDoc {

	@Schema(description = "配置行ID", example = "501")
	public Long id;

	@Schema(description = "模板 key", example = "yykweishop")
	public String template_name;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "组件名（goodsScroll/goodsGrid/goodsGridTab 等）", example = "goodsScroll")
	public String name;

	@Schema(description = "页面名（空白→index）", example = "index")
	public String page_name;

	@Schema(description = "配置参数（解码 Map + 固定键；键随组件；样例含已证固定键）", example = "{\"user_id\":0,\"distributor_id\":0,\"e_activity_id\":0,\"is_open\":true}")
	public java.util.Map<String, Object> params;
}
