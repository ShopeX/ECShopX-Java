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

package cn.shopex.ecshopx.espier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；街道社区节点（SubdistrictFrontApplicationService.entityToStableOrderedRow，9 固定键）。
 * 顶层节点（parent_id=0）另附 children（子层同 9 键无 children，两层树非递归）；distributor_id DB 逗号包围串拆分为字符串数组；regions_id JSON 解码失败静默 null。
 */
@Schema(name = "EspierFrontSubdistrictNode", description = "街道社区节点（9 固定键；顶层另有 children）")
public class EspierFrontSubdistrictNodeDoc {

	@Schema(description = "街道/社区 id", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "名称（排序键 label ASC）", example = "示例街道")
	public String label;

	@Schema(description = "父 id（顶层恒 0；子层=顶层 id）", example = "0")
	public Long parent_id;

	@Schema(description = "店铺 id 字符串数组（DB 逗号包围串去首尾逗号 split；空核 → 单元素空串）", example = "[\"0\"]")
	public java.util.List<Object> distributor_id;

	@Schema(description = "省（DB 原样，可 null）", example = "上海市", nullable = true)
	public String province;

	@Schema(description = "市（DB 原样，可 null）", example = "上海市", nullable = true)
	public String city;

	@Schema(description = "区（DB 原样，可 null）", example = "浦东新区", nullable = true)
	public String area;

	@Schema(description = "区域 id JSON（DB 串解码为数组/对象；null/空白/解析失败 → null）", example = "[310000,310100,310115]", nullable = true)
	public Object regions_id;
}
