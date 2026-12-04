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
 * 仅 OpenAPI 文档；自定义页面列表 data（恒 2 键）。WHERE company_id+page_type（缺省 normal）；
 * **template_name 键缺席 → WHERE template_name IS NULL**（提供键才 eq trim 值）；regionauth_id 键提供才过滤（parseLongOrZero）。
 * ORDER BY id DESC；total=0 → list=[]（不追加 regionauth_name）。
 */
@Schema(name = "WechatCustomizePageListData")
public class WechatCustomizePageListDataDoc {

	@Schema(description = "总数（selectCount）", example = "1")
	public Long total_count;

	@Schema(description = "当前页行（11 恒有 + regionauth_name + 条件键）")
	public java.util.List<WechatCustomizePageListRowDoc> list;
}
