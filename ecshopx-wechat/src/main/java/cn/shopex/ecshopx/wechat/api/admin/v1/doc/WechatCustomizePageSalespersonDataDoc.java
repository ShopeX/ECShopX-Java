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
 * 仅 OpenAPI 文档；导购货架首页成功 data（恒 1 键 id）。
 * 既有行：company_id+page_type=salesperson+template_name LIMIT 1 命中 → 该行 id。
 * 未命中：**GET 自动创建**默认页（page_name/page_description=导购货架首页、share_title/desc=导购货架、is_open=1、regionauth_id=0）并返回新自增 id；
 * 请求语言非 zh-CN 时写 4 键初始语言行（company_id/新 id 超 int 范围 → 422「商户标识超出有效范围」/「数据标识超出有效范围」）。
 */
@Schema(name = "WechatCustomizePageSalespersonData")
public class WechatCustomizePageSalespersonDataDoc {

	@Schema(description = "导购货架首页自定义页面 id（既有行 id 或自动创建的新 id）", example = "301")
	public Long id;
}
