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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长修改活动失败 data（message + status_code 422；DINGO_422）。
 * 文案：活动ID无效 / 无效的活动 / 活动名称不能为空且长度不能超过200 / 开始时间格式错误 / 结束时间格式错误 / 请选择商品 / 请选择自提点 / 商品参数错误 / 自提点参数错误 / 店铺ID格式错误 / 不能修改活动绑定的店铺 / 只能选择一个店铺的商品开团 / 未查询到更新数据（主表 UPDATE 0 行）/ 活动更新失败（INSERT 失败或未分类异常）。
 */
@Schema(name = "CommunityUpdateActivityBizFailData")
public class CommunityUpdateActivityBizFailDataDoc {

	@Schema(description = "错误文案（十四种固定）", example = "不能修改活动绑定的店铺")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
