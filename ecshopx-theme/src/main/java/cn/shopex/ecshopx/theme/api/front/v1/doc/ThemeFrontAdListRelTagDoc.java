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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；广告关联会员标签行（loadRelTagsGrouped，恒 2 键）。
 *
 * <p>登录会员按标签命中过滤（MemberTagsCheckAndProcessService.checkAndProcessTag 的 related=true）；
 * **匿名（claims 无有效 user_id）时所有带标签的广告被剔除**。
 */
@Schema(name = "ThemeFrontAdListRelTag", description = "广告关联会员标签（2 键）")
public class ThemeFrontAdListRelTagDoc {

	@Schema(description = "会员标签 ID", example = "9")
	public Long tag_id;

	@Schema(description = "会员标签名称", example = "高价值会员")
	public String tag_name;
}
