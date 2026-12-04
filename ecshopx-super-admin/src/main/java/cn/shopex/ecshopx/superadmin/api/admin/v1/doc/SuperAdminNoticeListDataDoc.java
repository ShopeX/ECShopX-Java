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


package cn.shopex.ecshopx.superadmin.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；公告列表 data（恒 2 键）。查询**无公司过滤（平台级公告）**，notice_id 倒序分页。
 */
@Schema(name = "SuperAdminNoticeListData")
public class SuperAdminNoticeListDataDoc {

	@Schema(description = "总数（selectPage total，int 截断）", example = "1")
	public Integer total_count;

	@Schema(description = "当前页公告行（每行恒 7 键，复用详情行 schema）")
	public java.util.List<SuperAdminNoticeRowDoc> list;
}
