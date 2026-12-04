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
 * 仅 OpenAPI 文档；广告位列表 data（恒 2 键）。ORDER BY sort DESC, id DESC 分页；
 * **distributor_id>0 时 LEFT JOIN rel_distributors 过滤（同广告位多店铺关联可产生重复行，count 同口径）**。
 */
@Schema(name = "ThemeAdPlaceListData")
public class ThemeAdPlaceListDataDoc {

	@Schema(description = "总数（count 同 JOIN 口径）", example = "1")
	public Long total_count;

	@Schema(description = "当前页行（每行恒 24 键）")
	public java.util.List<ThemeAdPlaceListRowDoc> list;
}
