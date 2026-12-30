package com.commander4j.tablemodel;

/**
 * @author David Garratt
 * 
 * Project Name : Commander4j
 * 
 * Filename     : JDBUsersTableModel.java
 * 
 * Package Name : com.commander4j.tablemodel
 * 
 * License      : GNU General Public License
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the 
 * License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public 
 * License along with this program.  If not, see
 * http://www.commander4j.com/website/license.html.
 * 
 */

import java.sql.ResultSet;
import java.util.HashMap;

import javax.swing.table.AbstractTableModel;

import com.commander4j.db.JDBUser;
import com.commander4j.sys.Common;

/**
 */
public class JDBUsersTableModel extends AbstractTableModel
{

	private static final long serialVersionUID = 1;
	public static final int UserID_Col = 0;
	public static final int Comment_Col = 1;
	public static final int Language_Col = 2;
	public static final int Enabled_Col = 3;
	public static final int Locked_Col = 4;
	public static final int AccountExpires_Col = 5;
	public static final int ExpiryDate_Col = 6;
	public static final int LastLogon_Col = 7;

	// Names of the columns - one per _Col constant above, in the same order.
	private String[] mcolNames = { "User ID", "Comment", "Language", "Enabled", "Locked", "Expires", "Expiry Date", "Last Logon" };
	private ResultSet mResultSet;
	
	private int prowCount = -1;
	private HashMap<Integer,JDBUser> cache = new HashMap<Integer,JDBUser>();
	
	public JDBUsersTableModel()
	{

	}

	public JDBUsersTableModel(ResultSet rs)
	{
		super();
		prowCount = -1;
		mResultSet = rs;
	}

	public int getColumnCount() {
		return mcolNames.length;
	}

	public int getRowCount() {
		try
		{
			if (prowCount <= 0)
			{
				mResultSet.last();
				prowCount = mResultSet.getRow();
				mResultSet.beforeFirst();
			}
			return prowCount;

		}
		catch (Exception e)
		{
			return 0;
		}
	}

	public void setValueAt(Object value, int row, int col) {

	}

	public String getColumnName(int col) {
		return mcolNames[col];
	}
    
	public Object getValueAt(int row, int col) {

		try
		{
			if (cache.containsKey(row)==false)
			{
				mResultSet.absolute(row + 1);
				final JDBUser prow = new JDBUser(Common.selectedHostID, Common.sessionID);
				prow.setUserId(mResultSet.getString("user_id"));
				prow.getPropertiesfromResultSet(mResultSet);
				cache.put(row, prow);
			}

			switch (col)
			{
			case UserID_Col:
				return cache.get(row).getUserId();
			case Comment_Col:
				return cache.get(row).getComment();
			case Language_Col:
				return cache.get(row).getLanguage();
			case Enabled_Col:
				Boolean cb1;
				if (cache.get(row).getAccountEnabled().equals("Y") == true)
				{
					cb1 = true;
				}
				else
				{
					cb1 = false;
				}
				return cb1;
			case Locked_Col:
				Boolean cb2;
				if (cache.get(row).getAccountLocked().equals("Y") == true)
				{
					cb2 = true;
				}
				else
				{
					cb2 = false;
				}
				return cb2;
			case LastLogon_Col:
				String result1 = "";
				try
				{
					result1 = cache.get(row).getLastLoginTimestamp().toString().substring(0, 16);
				}
				catch (Exception ex)
				{
					result1 = "";
				}
				return result1;
			case ExpiryDate_Col:
				String result2 = "";
				try
				{
					// The stored date is only meaningful when the account is set to expire.
					if (cache.get(row).getAccountExpires().equals("Y") == true)
					{
						result2 = cache.get(row).getAccountExpiryDate().toString().substring(0, 16);
					}
				}
				catch (Exception ex)
				{
					result2 = "";
				}
				return result2;
			case AccountExpires_Col:

				Boolean cb;
				if (cache.get(row).getAccountExpires().equals("Y") == true)
				{
					cb = true;
				}
				else
				{
					cb = false;
				}
				return cb;

			}

		}
		catch (Exception ex)
		{
			return "Error";
		}

		return new String();
	}
}
