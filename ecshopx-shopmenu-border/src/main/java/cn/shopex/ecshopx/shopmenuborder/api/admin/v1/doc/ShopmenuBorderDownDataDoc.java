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
 * 仅 OpenAPI 文档；导出平台菜单 data（恒 2 键 name/file）。
 * file 为 **data:text/plain;base64,{Base64(平铺行数组 JSON)}**；解码后每行=查询平铺 20 键 + name_lang 覆盖为
 * **全部配置语言键**（默认 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，各语言译文缺失为空串）；name 重置为主表原值。
 * 数据源：shop_menu WHERE disabled=false AND is_show=true（**无 company_id 过滤（实现如此）**）ORDER BY pid,sort LIMIT 1000；
 * version 参数：缺失/空白/0 → 不限版本；非零整数 → 限定；非数字 → 空导出。
 */
@Schema(name = "ShopmenuBorderDownData")
public class ShopmenuBorderDownDataDoc {

	@Schema(description = "文件名（菜单-yyyy-MM-dd.json，服务器默认时区当日）", example = "菜单-2026-12-04.json")
	public String name;

	@Schema(description = "data:text/plain;base64, 前缀 + Base64(平铺行数组 JSON UTF-8)；行结构见类说明",
			example = "data:text/plain;base64,W10=")
	public String file;
}
