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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存模板设置请求体（SettingController.saveTemplateSetting:169，JSON CT → query+body 覆盖，否则 body 优先）。
 * **screen.* 点键折叠进 screen 对象**（collapseScreenDotKeys:97-119）。仅消费 2 键（其余忽略）：
 * pc_banner（可选；集合原样〔**>4 张 → 422「PC端Banner轮播图最多可设置4张」**〕，非集合归 []）；
 * screen（对象或 screen.* 点键；brand_openstatus/cat_openstatus/point_openstatus **toString 严格 "true" 归一 Boolean**；
 * point_section 归一二元组数组〔List≥2 取前 2 / Map 双槽键 0・1 转对〕，其余键原样保留；
 * **归一后 point_openstatus=true 时 point_section 须 1-5 组且每组两槽非空白**，否则 422「积分区间最少设置1组」/
 * 「积分区间最多可设置5组」/「请设置完整的积分区间」）。
 */
@Schema(name = "PointsmallTemplateSettingSaveBody")
public class PointsmallTemplateSettingSaveBodyDoc {

	@Schema(description = "PC 轮播图 URL 数组（可选；**最多 4 张**否则嵌入 422「PC端Banner轮播图最多可设置4张」；非集合归 []）",
			example = "[\"https://example.com/banner.jpg\"]")
	public Object pc_banner;

	@Schema(description = "栏目开关（对象；亦支持 screen.brand_openstatus 等**点键折叠**；3 开关 toString 严格 \"true\" 归一 Boolean；"
			+ "point_section 二元组数组〔List≥2 取前 2 / Map 键 0・1 转对〕；point_openstatus=true 时须 1-5 组完整区间，"
			+ "否则嵌入 422 积分区间文案；其余键原样保留）",
			example = "{\"brand_openstatus\":\"true\",\"cat_openstatus\":\"true\",\"point_openstatus\":\"true\",\"point_section\":[[0,100]]}")
	public Object screen;
}