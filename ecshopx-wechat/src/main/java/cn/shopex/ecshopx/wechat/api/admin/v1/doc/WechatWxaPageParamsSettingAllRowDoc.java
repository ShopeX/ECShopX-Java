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
 * 仅 OpenAPI 文档；保存页面配置全集 config 单行（须 JSON 对象；行内其余键随组件原样入库 params）。
 * id>0（Number 或 trim 后整数串，非整数→0）→ UPDATE 既有行（company/template/page/version 不匹配 → 422「配置不存在」）；否则 INSERT 新行并回填自增 id 进 params。
 * name → wechat_weapp_setting.name（缺省 null）。sort_by：数组下标+1 / 对象整数键+1（非整数键/空白→1）。pages_template_id 固定 0。
 */
@Schema(name = "WechatWxaPageParamsSettingAllRow")
public class WechatWxaPageParamsSettingAllRowDoc {

	@Schema(description = "既有配置行ID（>0 更新；缺失/0/负数/非整数 → 插入新行并回填自增 id）", example = "501")
	public Object id;

	@Schema(description = "组件名（写 wechat_weapp_setting.name；缺省 null）", example = "goodsScroll")
	public String name;

	@Schema(description = "是否启用（组件参数，键随组件；行内其余键原样入 params 旧序列化格式）", example = "true")
	public Boolean is_open;

	@Schema(description = "组件数据（键随组件，如商品挂件 item_id 列表）", example = "[{\"item_id\":4001}]")
	public java.util.List<Object> data;
}
