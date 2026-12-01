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

package cn.shopex.ecshopx.companys.service.currency;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CurrencyOptionsService {

	/**
	 * {@code GET /currencyOptions} 数据源：币种字典（含 {@code decimals} 小数位元数据）。
	 *
	 * <p>ECX-11510 起该接口定位为「候选清单 + 元数据」，管理端币种代码支持“可选可输”：
	 * 选中字典内代码时自动带出全称/符号；也可自由输入未知代码（需自行填写全称与符号）。
	 */
	public Map<String, Object> getOptions() {
		List<Map<String, Object>> list = CurrencyPresetCatalog.toOptionList();
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("list", list);
		return data;
	}
}
