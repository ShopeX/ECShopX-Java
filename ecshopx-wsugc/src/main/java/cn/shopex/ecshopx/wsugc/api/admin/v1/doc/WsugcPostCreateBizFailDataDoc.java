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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发布笔记业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 */
@Schema(name = "WsugcPostCreateBizFailData")
public class WsugcPostCreateBizFailDataDoc {

	@Schema(description = "错误文案：封面图不能为空 / images参数不能为空（提供但空/序列化失败）/ image_path参数不能为空（缺席/标量/空）/ image_tag 格式无效 / post_id 格式无效（非整数）/ 未查询到更新数据（更新无行/重查无行）/ 无权访问该笔记（他租户行）", example = "封面图不能为空")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
