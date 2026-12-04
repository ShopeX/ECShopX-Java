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
 * 仅 OpenAPI 文档；公告行（ShopNoticeListService.toNoticeRow，**恒 7 键**；详情与列表共用）。
 */
@Schema(name = "SuperAdminNoticeRow")
public class SuperAdminNoticeRowDoc {

	@Schema(description = "公告ID", example = "1")
	public Long notice_id;

	@Schema(description = "公告类型（库内字符串原值）", example = "system")
	public String type;

	@Schema(description = "公告标题", example = "系统维护通知")
	public String title;

	@Schema(description = "公告链接", example = "https://example.com/notice/1")
	public String web_link;

	@Schema(description = "是否已发布（实体默认 false）", example = "true")
	public Boolean is_publish;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;
}
