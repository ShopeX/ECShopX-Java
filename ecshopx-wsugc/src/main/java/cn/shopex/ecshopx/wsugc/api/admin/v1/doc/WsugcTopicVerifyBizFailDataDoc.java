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
 * 仅 OpenAPI 文档；审核话题业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 * 五种文案：status参数不能为空（缺失/null/false/0/"0"/空白）；status参数格式无效（小数/超 int 范围/Boolean true/非数字串）；topic_id参数不能为空（缺失/null/false/空白/0/空集合）；topic_id 格式无效（元素 null/空白/非数字串）；未查询到更新数据（影响行数 < id 个数：他租户/不存在/重复 id）。
 */
@Schema(name = "WsugcTopicVerifyBizFailData")
public class WsugcTopicVerifyBizFailDataDoc {

	@Schema(description = "错误文案（五种固定）", example = "未查询到更新数据")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
