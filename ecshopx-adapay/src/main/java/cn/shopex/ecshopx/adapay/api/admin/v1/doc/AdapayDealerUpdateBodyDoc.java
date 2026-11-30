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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；经销商端账号编辑请求体（{@code @RequestBody Map}，仅读取 password 键）。
 * 证据：{@code DealerController.update}（body.password 优先于同名 query）。
 */
@Schema(name = "AdapayDealerUpdateBody", description = "经销商端账号编辑 JSON body（可选；仅 password 键被读取）")
public class AdapayDealerUpdateBodyDoc {

	@Schema(
			description =
					"新密码明文；trim 后非空才生效，优先于同名 query 参数；6-16 位（否则「密码必须6-16位」）；"
							+ "body 与 query 均缺失/空白报「密码不能为空」。示例为演示值",
			example = "abc123456")
	public String password;
}